package tn.esprit.notificationservice.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Message publié par Catalogue (routing key : alert.matched). Les champs inconnus sont ignorés. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AlertMatchedEvent(
        String alertId,
        String userId,
        String listingId,
        String listingTitle
) {}
