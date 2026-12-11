package tn.esprit.creditpaymentservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.creditpaymentservice.dto.SubscriptionResponse;
import tn.esprit.creditpaymentservice.service.SubscriptionService;

import java.util.UUID;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private static final String USER_HEADER = "X-User-Id";

    private final SubscriptionService subscriptionService;

    @PostMapping
    public ResponseEntity<SubscriptionResponse> subscribePremium(@RequestHeader(USER_HEADER) UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(subscriptionService.subscribePremium(userId));
    }

    @GetMapping("/me")
    public SubscriptionResponse getMySubscription(@RequestHeader(USER_HEADER) UUID userId) {
        return subscriptionService.getMySubscription(userId);
    }
}
