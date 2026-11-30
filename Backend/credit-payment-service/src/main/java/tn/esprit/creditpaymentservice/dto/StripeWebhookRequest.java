package tn.esprit.creditpaymentservice.dto;

import jakarta.validation.constraints.NotBlank;

public record StripeWebhookRequest(
        @NotBlank String stripeRef,
        @NotBlank String eventType
) {}
