package tn.esprit.creditpaymentservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import tn.esprit.creditpaymentservice.entity.PaymentPurpose;

import java.math.BigDecimal;

public record PaymentCreateRequest(
        @NotNull @DecimalMin("0.50") BigDecimal amountTnd,
        @NotNull PaymentPurpose purpose,
        Integer creditsToPurchase
) {}
