package tn.esprit.creditpaymentservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.creditpaymentservice.dto.SubscriptionResponse;
import tn.esprit.creditpaymentservice.entity.*;
import tn.esprit.creditpaymentservice.exception.ResourceNotFoundException;
import tn.esprit.creditpaymentservice.mapper.SubscriptionMapper;
import tn.esprit.creditpaymentservice.repository.PaymentRepository;
import tn.esprit.creditpaymentservice.repository.SubscriptionRepository;
import tn.esprit.creditpaymentservice.repository.WalletRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    public static final BigDecimal PREMIUM_PRICE_TND = new BigDecimal("9.90");

    private final SubscriptionRepository subscriptionRepository;
    private final WalletRepository walletRepository;
    private final PaymentRepository paymentRepository;
    private final SubscriptionMapper mapper;

    @Transactional
    public SubscriptionResponse subscribePremium(UUID userId) {
        Subscription sub = subscriptionRepository.findByUserId(userId)
                .orElseGet(() -> Subscription.builder()
                        .userId(userId)
                        .plan(SubscriptionPlan.FREE)
                        .status(SubscriptionStatus.ACTIVE)
                        .build());

        if (sub.getPlan() == SubscriptionPlan.PREMIUM && sub.getStatus() == SubscriptionStatus.ACTIVE) {
            throw new IllegalStateException("User already has an active PREMIUM subscription");
        }

        String stripeRef = "pi_test_sub_" + UUID.randomUUID().toString().substring(0, 8);
        paymentRepository.save(Payment.builder()
                .userId(userId)
                .amountTnd(PREMIUM_PRICE_TND)
                .commissionTnd(BigDecimal.ZERO)
                .purpose(PaymentPurpose.PREMIUM_SUBSCRIPTION)
                .stripeRef(stripeRef)
                .status(PaymentStatus.SUCCEEDED)
                .build());

        sub.activatePremium(LocalDateTime.now());
        subscriptionRepository.save(sub);

        walletRepository.findByUserId(userId).ifPresent(wallet -> {
            wallet.upgradeToPremium();
            walletRepository.save(wallet);
        });

        return mapper.toResponse(sub);
    }

    @Transactional(readOnly = true)
    public SubscriptionResponse getMySubscription(UUID userId) {
        Subscription sub = subscriptionRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found for user " + userId));
        return mapper.toResponse(sub);
    }
}
