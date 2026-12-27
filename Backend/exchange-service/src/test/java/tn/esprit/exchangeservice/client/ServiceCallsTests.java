package tn.esprit.exchangeservice.client;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.http.HttpMessageConvertersAutoConfiguration;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.autoconfigure.security.oauth2.client.servlet.OAuth2ClientAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tn.esprit.exchangeservice.client.dto.HoldCreateRequest;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/** Les appels Feign portent le token du service. Keycloak et les autres services sont simulés. */
@SpringBootTest(classes = ServiceCallsTests.TestApp.class)
class ServiceCallsTests {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final AtomicInteger TOKEN_REQUESTS = new AtomicInteger();
    private static HttpServer server;

    @Configuration
    @EnableWebSecurity
    @EnableFeignClients(clients = {UserClient.class, CreditClient.class})
    @Import(FeignAuthInterceptor.class)
    @ImportAutoConfiguration({JacksonAutoConfiguration.class, HttpMessageConvertersAutoConfiguration.class,
            FeignAutoConfiguration.class, OAuth2ClientAutoConfiguration.class})
    static class TestApp {
    }

    @Autowired
    private UserClient userClient;
    @Autowired
    private CreditClient creditClient;

    @BeforeAll
    static void startServer() {
        server();
    }

    private static synchronized HttpServer server() {
        if (server == null) {
            try {
                server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
            server.createContext("/token", exchange -> {
                TOKEN_REQUESTS.incrementAndGet();
                reply(exchange, 200, "{\"access_token\":\"token-du-service\",\"token_type\":\"Bearer\",\"expires_in\":300}");
            });
            server.createContext("/api", exchange -> {
                if (!"Bearer token-du-service".equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
                    reply(exchange, 403, "{}");
                } else if (exchange.getRequestURI().getPath().startsWith("/api/users/")) {
                    reply(exchange, 200, "{\"id\":\"" + USER_ID + "\",\"email\":\"a@b.tn\",\"firstName\":\"A\","
                            + "\"role\":\"USER\",\"verified\":true,\"active\":true,\"createdAt\":\"2026-12-27T10:00:00\"}");
                } else {
                    reply(exchange, 201, "{\"id\":\"" + UUID.randomUUID() + "\",\"amount\":5,\"status\":\"HELD\"}");
                }
            });
            server.start();
        }
        return server;
    }

    private static void reply(com.sun.net.httpserver.HttpExchange exchange, int status, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        String url = "http://localhost:" + server().getAddress().getPort();
        registry.add("INTERNAL_CLIENT_SECRET", () -> "secret-de-test");
        registry.add("spring.security.oauth2.client.provider.keycloak.token-uri", () -> url + "/token");
        registry.add("spring.cloud.openfeign.client.config.user-service.url", () -> url);
        registry.add("spring.cloud.openfeign.client.config.credit-payment.url", () -> url);
    }

    @AfterAll
    static void stopServer() {
        server.stop(0);
    }

    @Test
    void lesAppelsUtilisentLeTokenDuService_demandeUneSeuleFois() {
        assertThat(userClient.getUserById(USER_ID.toString()).id()).isEqualTo(USER_ID);
        assertThat(creditClient.createHold(new HoldCreateRequest(UUID.randomUUID(), USER_ID, 5)).status())
                .isEqualTo("HELD");
        assertThat(TOKEN_REQUESTS).hasValue(1);
    }
}
