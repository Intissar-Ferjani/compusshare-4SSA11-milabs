package tn.esprit.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.stripPrefix;
import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;

@Configuration
public class GatewayConfig implements WebMvcConfigurer {

    // the Exchange route
    @Bean
    public RouterFunction<ServerResponse> exchangeRoute() {
        return GatewayRouterFunctions.route("EXCHANGE")
                .route(
                        request -> request.path().startsWith("/exchange/"),
                        HandlerFunctions.http()
                )
                .before(uri("http://localhost:8084"))
                .before(stripPrefix(1))
                .build();
    }

    // Pret-Materiel route
    @Bean
    public RouterFunction<ServerResponse> materialRoute() {
        return GatewayRouterFunctions.route("MATERIAL")
                .route(
                        request -> request.path().startsWith("/material/"),
                        HandlerFunctions.http()
                )
                .before(uri("http://localhost:8087"))
                .before(stripPrefix(1))
                .build();
    }


    // 2. Configure CORS
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:8084", "http://localhost:8087")
                .allowedMethods(
                        "GET", "POST", "PUT",
                        "PATCH", "DELETE", "OPTIONS"
                )
                .allowedHeaders("*")
                .allowCredentials(false)
                .maxAge(3600);
    }
}
