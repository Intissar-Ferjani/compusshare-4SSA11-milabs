package tn.esprit.exchangeservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.esprit.exchangeservice.client.dto.ListingDto;

@FeignClient(name = "CATALOGUE")
public interface CatalogueClient {

    @GetMapping("/api/listings/{id}")
    ListingDto getListingById(@PathVariable("id") String id);
}
