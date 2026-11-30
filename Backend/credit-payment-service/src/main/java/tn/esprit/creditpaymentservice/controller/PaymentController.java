package tn.esprit.creditpaymentservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.creditpaymentservice.dto.PaymentCreateRequest;
import tn.esprit.creditpaymentservice.dto.PaymentResponse;
import tn.esprit.creditpaymentservice.dto.StripeWebhookRequest;
import tn.esprit.creditpaymentservice.service.PaymentService;

import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private static final String USER_HEADER = "X-User-Id";

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
            @RequestHeader(USER_HEADER) UUID userId,
            @Valid @RequestBody PaymentCreateRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.createPayment(userId, dto));
    }

    @PostMapping("/webhook")
    public PaymentResponse handleWebhook(
            @RequestHeader(value = "Stripe-Signature", required = false) String signature,
            @Valid @RequestBody StripeWebhookRequest dto) {
        return paymentService.handleWebhook(signature, dto);
    }
}
