package tn.esprit.catalogue.event;

import java.time.LocalDateTime;

/** Publié par Catalogue quand une annonce est créée (routing key : listing.created). */
public record ListingCreatedEvent(
        String listingId,
        String ownerId,
        String title,
        String categoryId,
        String type,
        LocalDateTime occurredAt
) {}
