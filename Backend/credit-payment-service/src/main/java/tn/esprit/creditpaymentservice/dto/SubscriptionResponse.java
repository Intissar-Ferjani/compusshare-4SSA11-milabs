package tn.esprit.creditpaymentservice.dto;

import tn.esprit.creditpaymentservice.entity.SubscriptionPlan;
import tn.esprit.creditpaymentservice.entity.SubscriptionStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record SubscriptionResponse(
        UUID id,
        UUID userId,
        SubscriptionPlan plan,
        LocalDateTime startDate,
        LocalDateTime endDate,
        SubscriptionStatus status
) {}
