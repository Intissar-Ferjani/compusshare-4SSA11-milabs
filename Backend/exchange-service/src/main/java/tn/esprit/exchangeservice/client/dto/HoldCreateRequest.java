package tn.esprit.exchangeservice.client.dto;

import java.util.UUID;

public record HoldCreateRequest(
        UUID exchangeId,
        UUID userId,
        int amount
) {}
