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
                // Exchange API
                .route("exchange-api", r -> r.path("/api/exchanges/**")
                        .uri("lb://exchange"))
                // Exchange docs (used by Swagger)
                .route("exchange-docs", r -> r.path("/exchange/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://exchange"))
                // Same pattern for the other services, for example:
                // .route("user-api", r -> r.path("/api/users/**").uri("lb://user-service"))
                .build();
    }
}
