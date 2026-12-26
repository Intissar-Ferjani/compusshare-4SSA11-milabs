package tn.esprit.exchangeservice.client.dto;

import java.util.UUID;

public record HoldResponse(
        UUID id,
        UUID exchangeId,
        UUID walletId,
        int amount,
        String status
) {}
