package tn.esprit.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;

@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                //--------------- Exchange
                // Exchange API
                .route("exchange-api", r -> r.path("/api/exchanges/**")
                        .uri("lb://exchange"))
                // Exchange docs (used by Swagger)
                .route("exchange-docs", r -> r.path("/exchange/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://exchange"))

                //--------------- Loan
                // Pret Materiel API
                .route("pret-materiel-api", r -> r.path("/api/loans/**")
                        .uri("lb://pret-materiel-service"))
                // Pret Materiel Docs (used by Swagger)
                .route("pret-materiel-docs", r -> r.path("/pret-materiel-service/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://pret-materiel-service"))

                //--------------- Moderation
                .route("moderation-api", r -> r.path("/api/moderation-actions/**")
                        .uri("lb://moderation"))
                // Exchange docs (used by Swagger)
                .route("moderation-docs", r -> r.path("/moderation/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://moderation"))

                //--------------- Notification
                .route("notification-api", r -> r.path("/api/notifications/**")
                        .uri("lb://notification-service"))
                // Exchange docs (used by Swagger)
                .route("notification-docs", r -> r.path("/notification/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://notification-service"))

                // =============== USER AUTH ===============

                .route("user-auth", r -> r.path("/api/auth/**")
                        .uri("lb://user-service"))


                // =============== USER MANAGEMENT ===============

                .route("user-api", r -> r.path(
                                "/api/users",
                                "/api/users/**")
                        .uri("lb://user-service"))


                // =============== USER PROFILES ===============

                .route("user-profiles", r -> r.path(
                                "/api/profiles",
                                "/api/profiles/**")
                        .uri("lb://user-service"))


                // =============== USER SWAGGER ===============

                .route("user-docs", r -> r.path("/user/v3/api-docs")
                        .filters(f -> f.rewritePath(
                                "/user/v3/api-docs",
                                "/v3/api-docs"))
                        .uri("lb://user-service"))



                //--------------- Catalogue
                // Catalogue API (listings, categories, alerts)
                .route("catalogue-api", r -> r.path(
                        "/api/listings", "/api/listings/**",
                        "/api/categories", "/api/categories/**",
                        "/api/alerts", "/api/alerts/**")
                .uri("lb://catalogue"))
                // Catalogue docs (used by Swagger)
                .route("catalogue-docs", r -> r.path("/catalogue/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://catalogue"))

                //--------------- payment
                // Credit & Payment API
                .route("credit-api", r -> r.path(
                                "/api/wallets/**",
                                "/api/subscriptions/**",
                                "/api/payments/**")
                        .uri("lb://credit-payment"))
                // Credit & Payment docs (used by Swagger)
                .route("credit-docs", r -> r.path("/credit-payment/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://credit-payment"))



                .build();


    }
}
