package tn.esprit.gateway;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Règles d'accès de la gateway. Un faux microservice renvoie le chemin et l'identité qu'il a reçus. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewaySecurityTests {

    private static final SecretKey KEY =
            new SecretKeySpec("cle-de-test-de-32-octets-minimum!!".getBytes(), "HmacSHA256");
    private static final String VICTIM = UUID.randomUUID().toString();
    private static final HttpServer SERVICE = startService();

    /** Remplace la vérification des signatures Keycloak par une clé connue du test. */
    @TestConfiguration
    static class TestTokens {
        @Bean
        ReactiveJwtDecoder jwtDecoder() {
            return NimbusReactiveJwtDecoder.withSecretKey(KEY).build();
        }
    }

    @DynamicPropertySource
    static void services(DynamicPropertyRegistry registry) {
        registry.add("eureka.client.enabled", () -> false);
        for (String name : List.of("user-service", "exchange", "pret-materiel-service", "moderation",
                "notification-service", "catalogue", "credit-payment")) {
            registry.add("spring.cloud.discovery.client.simple.instances." + name + "[0].uri",
                    () -> "http://localhost:" + SERVICE.getAddress().getPort());
        }
    }

    @Value("${local.server.port}")
    int port;

    private WebTestClient client;
    private final String userId = UUID.randomUUID().toString();
    private final String userToken = token(userId, "USER");
    private final String adminToken = token(UUID.randomUUID().toString(), "USER", "ADMIN");

    @BeforeEach
    void setUp() {
        client = WebTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    @AfterAll
    static void stopService() {
        SERVICE.stop(0);
    }

    @Test
    void lIdentiteVientDuToken_jamaisDuClient() {
        client.get().uri("/api/exchanges/me")
                .header("Authorization", "Bearer " + userToken)
                .header("X-User-Id", VICTIM)
                .header("x-user-id", VICTIM)
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("/api/exchanges/me user=[" + userId + "]");
    }

    @Test
    void uneRoutePubliqueNeTransmetPasUneIdentiteInventee() {
        client.post().uri("/api/payments/webhook").header("X-User-Id", VICTIM).exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("/api/payments/webhook user=null");
    }

    @Test
    void sansTokenOuAvecUnTokenInvalide_401() {
        client.get().uri("/api/exchanges/me").header("X-User-Id", VICTIM).exchange()
                .expectStatus().isUnauthorized()
                .expectBody().jsonPath("$.status").isEqualTo(401);
        call("GET", "/api/exchanges/me", "n.importe.quoi", 401);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /api/users/me", "GET, /api/profiles/me", "GET, /api/availabilities", "GET, /api/loans/me",
            "GET, /api/listings", "POST, /api/listings", "GET, /api/alerts", "GET, /api/categories",
            "GET, /api/reviews", "POST, /api/reviews", "POST, /api/reports", "GET, /api/badges",
            "GET, /api/notifications/me", "POST, /api/telegram/link", "POST, /api/payments",
            "GET, /api/wallets/me", "GET, /api/subscriptions/me"})
    void routesPourToutUtilisateurConnecte(String method, String path) {
        call(method, path, null, 401);
        call(method, path, userToken, 200);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /api/moderation-actions", "POST, /api/moderation-actions", "DELETE, /api/moderation-actions/1",
            "GET, /api/reports", "PUT, /api/reports/1", "POST, /api/categories", "DELETE, /api/categories/1",
            "POST, /api/badges", "POST, /api/user-badges", "PUT, /api/reputation-scores/1",
            "POST, /api/notifications", "POST, /api/wallets/holds"})
    void routesReserveesALAdmin(String method, String path) {
        call(method, path, null, 401);
        call(method, path, userToken, 403);
        call(method, path, adminToken, 200);
    }

    @ParameterizedTest
    @CsvSource({
            "/moderation/api/moderation-actions", "/credit-payment/api/wallets/me", "/exchange/api/exchanges/me",
            "/user-service/api/users", "/credit-payment/actuator/health",
            "/moderation/v3/api-docs/../../api/moderation-actions"})
    void lesPrefixesDeServiceNeContournentPasLesRegles(String path) {
        client.get().uri(java.net.URI.create("http://localhost:" + port + path))
                .header("Authorization", "Bearer " + userToken)
                .exchange().expectStatus().is4xxClientError();
    }

    @ParameterizedTest
    @CsvSource({
            "/user/v3/api-docs", "/exchange/v3/api-docs", "/pret-materiel-service/v3/api-docs",
            "/moderation/v3/api-docs", "/notification/v3/api-docs", "/catalogue/v3/api-docs",
            "/credit-payment/v3/api-docs"})
    void laDocumentationEstPublique(String path) {
        client.get().uri(path).exchange().expectStatus().isOk()
                .expectBody(String.class).isEqualTo("/v3/api-docs user=null");
    }

    @Test
    void connexionEtSantePubliques() {
        call("POST", "/api/auth/login", null, 200);
        call("GET", "/actuator/health", null, 200);
        call("GET", "/actuator/info", null, 401);
    }

    private void call(String method, String path, String token, int expected) {
        client.method(HttpMethod.valueOf(method)).uri(path)
                .headers(headers -> {
                    if (token != null) {
                        headers.setBearerAuth(token);
                    }
                })
                .exchange().expectStatus().isEqualTo(expected);
    }

    private static HttpServer startService() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.createContext("/", exchange -> {
                byte[] body = (exchange.getRequestURI().getPath() + " user="
                        + exchange.getRequestHeaders().get("X-User-Id")).getBytes();
                exchange.sendResponseHeaders(200, body.length);
                exchange.getResponseBody().write(body);
                exchange.close();
            });
            server.start();
            return server;
        } catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static String token(String subject, String... roles) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(subject)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .claim("realm_access", Map.of("roles", List.of(roles)))
                .build();
        return new NimbusJwtEncoder(new ImmutableSecret<>(KEY)).encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }
}
