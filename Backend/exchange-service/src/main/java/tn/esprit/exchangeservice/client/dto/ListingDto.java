package tn.esprit.exchangeservice.client.dto;

public record ListingDto(
        String id,
        String type,
        String title,
        String ownerId,
        Integer priceCredits,
        String status
) {}
