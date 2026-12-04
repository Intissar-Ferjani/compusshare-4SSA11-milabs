package tn.esprit.creditpaymentservice;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@OpenAPIDefinition(
        servers = {
                @Server(url = "http://localhost:5000/credit")
        }
)
@SpringBootApplication
public class CreditPaymentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CreditPaymentServiceApplication.class, args);
    }
}
