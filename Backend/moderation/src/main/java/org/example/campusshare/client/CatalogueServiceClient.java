package org.example.campusshare.client;

import org.example.campusshare.dto.ListingDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client Feign pour communiquer avec le microservice Catalogue
 * Communication synchrone via REST
 */
@FeignClient(name = "catalogue", path = "/api/listings")
public interface CatalogueServiceClient {
    
    /**
     * Récupérer les informations d'un listing par son ID
     * Utilisé pour vérifier l'existence d'une offre lors de la création d'un report
     */
    @GetMapping("/{id}")
    ListingDTO getListingById(@PathVariable("id") Long id);
}
