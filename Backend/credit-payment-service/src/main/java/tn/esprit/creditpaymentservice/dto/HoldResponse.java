package tn.esprit.creditpaymentservice.dto;

import tn.esprit.creditpaymentservice.entity.HoldStatus;

import java.util.UUID;

public record HoldResponse(
        UUID id,
        UUID exchangeId,
        UUID walletId,
        int amount,
        HoldStatus status
) {}
