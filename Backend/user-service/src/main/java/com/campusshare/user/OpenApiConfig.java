package com.campusshare.user.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Token Keycloak obtenu via POST /api/auth/login"
)
public class OpenApiConfig {

    @Bean
    public OpenAPI campusShareOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("CampusShare - User Service API")
                        .description("API de gestion des utilisateurs et profils")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("CampusShare Team")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:5000")
                                .description("API Gateway")
                ));
    }
}
