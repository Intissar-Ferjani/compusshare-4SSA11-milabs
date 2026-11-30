package tn.esprit.creditpaymentservice.dto;

import tn.esprit.creditpaymentservice.entity.TransactionType;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreditTransactionResponse(
        UUID id,
        UUID walletId,
        int amount,
        TransactionType type,
        UUID exchangeId,
        LocalDateTime createdAt
) {}
