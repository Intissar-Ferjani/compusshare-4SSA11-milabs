package tn.esprit.creditpaymentservice.dto;

import tn.esprit.creditpaymentservice.entity.PaymentPurpose;
import tn.esprit.creditpaymentservice.entity.PaymentStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID userId,
        BigDecimal amountTnd,
        BigDecimal commissionTnd,
        PaymentPurpose purpose,
        String stripeRef,
        PaymentStatus status
) {}
