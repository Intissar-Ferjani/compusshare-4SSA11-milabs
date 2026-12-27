package tn.esprit.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    /**
     * Chaque API n'a qu'un seul chemin public. Les préfixes de service (/exchange, /moderation...)
     * ne donnent accès qu'à la documentation : ils ne doivent pas contourner SecurityConfig.
     */
    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                // --------------- User
                .route("user-api", r -> r.path("/api/auth/**", "/api/users/**", "/api/profiles/**")
                        .uri("lb://user-service"))
                .route("user-docs", r -> r.path("/user/v3/api-docs/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://user-service"))

                // --------------- Exchange
                .route("exchange-api", r -> r.path("/api/exchanges/**", "/api/availabilities/**")
                        .uri("lb://exchange"))
                .route("exchange-docs", r -> r.path("/exchange/v3/api-docs/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://exchange"))

                // --------------- Loan
                .route("pret-materiel-api", r -> r.path("/api/loans/**")
                        .uri("lb://pret-materiel-service"))
                .route("pret-materiel-docs", r -> r.path("/pret-materiel-service/v3/api-docs/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://pret-materiel-service"))

                // --------------- Moderation
                .route("moderation-api", r -> r.path(
                                "/api/moderation-actions/**", "/api/reports/**", "/api/reviews/**",
                                "/api/badges/**", "/api/user-badges/**", "/api/reputation-scores/**")
                        .uri("lb://moderation"))
                .route("moderation-docs", r -> r.path("/moderation/v3/api-docs/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://moderation"))

                // --------------- Notification
                .route("notification-api", r -> r.path("/api/notifications/**", "/api/telegram/**")
                        .uri("lb://notification-service"))
                .route("notification-docs", r -> r.path("/notification/v3/api-docs/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://notification-service"))

                // --------------- Catalogue
                .route("catalogue-api", r -> r.path(
                                "/api/listings/**", "/api/categories/**", "/api/alerts/**")
                        .uri("lb://catalogue"))
                .route("catalogue-docs", r -> r.path("/catalogue/v3/api-docs/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://catalogue"))

                // --------------- Payment
                .route("credit-api", r -> r.path(
                                "/api/payments/**", "/api/wallets/**", "/api/subscriptions/**")
                        .uri("lb://credit-payment"))
                .route("credit-docs", r -> r.path("/credit-payment/v3/api-docs/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://credit-payment"))
                .build();
    }
}
