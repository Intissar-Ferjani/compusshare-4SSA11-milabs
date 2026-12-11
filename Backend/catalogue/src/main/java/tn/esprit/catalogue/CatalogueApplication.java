package tn.esprit.catalogue;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
@OpenAPIDefinition(
        servers = {
                @Server(url = "http://localhost:5000/catalogue")
        }
)
@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = {"tn.esprit.catalogue", "controller", "service", "model"})
@EnableMongoRepositories(basePackages = {"repository"})
public class CatalogueApplication {
    public static void main(String[] args) {
        SpringApplication.run(CatalogueApplication.class, args);
    }
}