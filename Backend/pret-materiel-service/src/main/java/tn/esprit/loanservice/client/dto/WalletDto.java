package tn.esprit.loanservice.client.dto;

import java.util.UUID;

/** Portefeuille renvoyé par credit-payment : GET /api/wallets/me. */
public record WalletDto(UUID id, UUID userId, int availableBalance, int blockedCredits, int cap) {}
