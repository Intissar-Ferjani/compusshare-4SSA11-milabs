package tn.esprit.exchangeservice;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .servers(List.of(
                        new Server().url("http://localhost:8087").description("Service on 8087"),
                        new Server().url("http://localhost:8088").description("Service on 8088"),
                        new Server().url("http://localhost:8086").description("Service on 8086"),
                        new Server().url("http://localhost:8085").description("Service on 8085"),
                        new Server().url("http://localhost:8081").description("Service on 8081"),
                        new Server().url("http://localhost:8084").description("Exchange service (8084)")
                ));
    }
}