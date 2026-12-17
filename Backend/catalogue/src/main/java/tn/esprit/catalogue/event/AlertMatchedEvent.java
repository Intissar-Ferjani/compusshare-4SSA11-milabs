package tn.esprit.catalogue.event;

import java.time.LocalDateTime;

/** Publié par Catalogue quand une annonce correspond à une alerte (routing key : alert.matched). Consommé par Notification. */
public record AlertMatchedEvent(
        String alertId,
        String userId,
        String listingId,
        String listingTitle,
        LocalDateTime occurredAt
) {}
