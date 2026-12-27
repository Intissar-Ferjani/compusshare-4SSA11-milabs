package org.example.campusshare;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI(
            @Value("${campusshare.openapi.server-url:http://localhost:5000}") String serverUrl) {
        return new OpenAPI()
                .servers(List.of(
                        new Server().url(serverUrl).description(
                                "/".equals(serverUrl) ? "Current Server" : "API Gateway"
                        )
                ))
                // Bouton "Authorize" de Swagger : token obtenu via POST /api/auth/login
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
