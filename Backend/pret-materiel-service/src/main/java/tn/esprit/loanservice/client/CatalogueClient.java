package tn.esprit.loanservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.esprit.loanservice.client.dto.ListingDto;

/** name = nom du service dans Eureka. */
@FeignClient(name = "CATALOGUE")
public interface CatalogueClient {

    @GetMapping("/api/listings/{id}")
    ListingDto findById(@PathVariable("id") String id);
}
