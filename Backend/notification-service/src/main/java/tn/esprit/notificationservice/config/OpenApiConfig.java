package tn.esprit.notificationservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean public OpenAPI notificationOpenAPI() {
        return new OpenAPI().info(new Info().title("CampusShare+ - Notification API")
                .description("API du microservice commun de notifications. Authentification de démonstration par en-tête X-User-Id.")
                .version("1.0.0"));
    }
}
