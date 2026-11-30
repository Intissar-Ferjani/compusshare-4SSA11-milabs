package tn.esprit.creditpaymentservice.dto;

import java.util.UUID;

public record WalletResponse(
        UUID id,
        UUID userId,
        int availableBalance,
        int blockedCredits,
        int cap
) {}
