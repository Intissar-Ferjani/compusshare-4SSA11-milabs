package tn.esprit.creditpaymentservice.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Règles d'accès du service, sans base de données ni Keycloak. */
@SpringJUnitWebConfig({SecurityConfig.class, SecurityConfigTests.TestApp.class})
class SecurityConfigTests {

    private static final SecretKey KEY =
            new SecretKeySpec("cle-de-test-de-32-octets-minimum!!".getBytes(), "HmacSHA256");
    private static final String VICTIM = UUID.randomUUID().toString();

    /** Répond à toutes les routes avec l'identité reçue par le controller. */
    @Configuration
    @EnableWebMvc
    @RestController
    static class TestApp {
        @Bean
        JwtDecoder jwtDecoder() {
            return NimbusJwtDecoder.withSecretKey(KEY).build();
        }

        @RequestMapping("/**")
        String whoAmI(@RequestHeader(value = "X-User-Id", required = false) String userId) {
            return "user=" + userId;
        }
    }

    private final String userId = UUID.randomUUID().toString();
    private final String userToken = token(userId, "USER");
    private final String adminToken = token(UUID.randomUUID().toString(), "USER", "ADMIN");
    private MockMvc mvc;

    @BeforeEach
    void setUp(WebApplicationContext context) {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
    }

    @Test
    void lIdentiteVientDuToken_jamaisDuClient() throws Exception {
        mvc.perform(request(HttpMethod.GET, "/api/test")
                        .header("Authorization", "Bearer " + userToken)
                        .header("X-User-Id", VICTIM))
                .andExpect(status().isOk())
                .andExpect(content().string("user=" + userId));
    }

    @Test
    void unAutreServicePeutBloquerDesCredits() throws Exception {
        call("POST", "/api/wallets/holds", token(UUID.randomUUID().toString(), "SERVICE"), 200);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /v3/api-docs, 200, 200, 200", "GET, /actuator/health, 200, 200, 200",
            "GET, /actuator/metrics, 401, 403, 200",
            "POST, /api/payments/webhook, 200, 200, 200", "POST, /api/payments, 401, 200, 200",
            "POST, /api/wallets/holds, 401, 403, 200", "GET, /api/wallets/me, 401, 200, 200"})
    void reglesDAcces(String method, String path, int anonymous, int user, int admin) throws Exception {
        call(method, path, null, anonymous);
        call(method, path, "n.importe.quoi", 401);
        call(method, path, userToken, user);
        call(method, path, adminToken, admin);
    }

    private void call(String method, String path, String token, int expected) throws Exception {
        var request = request(HttpMethod.valueOf(method), path).header("X-User-Id", VICTIM);
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        mvc.perform(request).andExpect(status().is(expected));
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
