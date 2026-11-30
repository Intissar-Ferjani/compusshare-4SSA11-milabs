package com.campusshare.user.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration Swagger / OpenAPI 3.
 *
 * Affiche le bouton « Authorize » permettant de saisir un Bearer JWT
 * et de tester les endpoints protégés directement depuis l'UI Swagger.
 *
 * URL : http://localhost:8081/swagger-ui/index.html
 */
@Configuration
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Saisir le token JWT obtenu via POST /api/auth/login"
)
public class OpenApiConfig {

    @Bean
    public OpenAPI campusShareOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("CampusShare — User Service API")
                        .description("Microservice de gestion des utilisateurs et profils CampusShare")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("CampusShare Team")
                                .email("contact@campusshare.com")));
    }
}
