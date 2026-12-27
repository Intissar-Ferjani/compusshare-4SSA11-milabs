package tn.esprit.loanservice.client.dto;

/** Annonce renvoyée par catalogue : GET /api/listings/{id}. */
public record ListingDto(String id, String type, String title, String description, String ownerId,
                         Integer priceCredits, String status) {}
