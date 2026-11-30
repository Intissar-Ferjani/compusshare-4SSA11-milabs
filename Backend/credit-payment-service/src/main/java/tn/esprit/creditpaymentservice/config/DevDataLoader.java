package tn.esprit.creditpaymentservice.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import tn.esprit.creditpaymentservice.dto.HoldCreateRequest;
import tn.esprit.creditpaymentservice.repository.WalletRepository;
import tn.esprit.creditpaymentservice.service.SubscriptionService;
import tn.esprit.creditpaymentservice.service.WalletService;

import java.util.UUID;

/**
 * Dummy data for local testing only. Runs with the "dev" profile
 * (VM option: -Dspring.profiles.active=dev) and only if the table is empty.
 */
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DevDataLoader implements CommandLineRunner {

    public static final UUID ALICE = UUID.fromString("11111111-1111-1111-1111-111111111111");
    public static final UUID BOB   = UUID.fromString("22222222-2222-2222-2222-222222222222");
    public static final UUID CHARLIE = UUID.fromString("33333333-3333-3333-3333-333333333333");

    private final WalletRepository walletRepository;
    private final WalletService walletService;
    private final SubscriptionService subscriptionService;

    @Override
    public void run(String... args) {
        if (walletRepository.count() > 0) return;

        // 1) Create welcome wallets (10 credits each, cap 100)
        walletService.createWelcomeWallet(ALICE);
        walletService.createWelcomeWallet(BOB);
        walletService.createWelcomeWallet(CHARLIE);

        // 2) Alice holds 3 credits for an exchange
        walletService.createHold(new HoldCreateRequest(
                UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"),
                ALICE,
                3
        ));

        // 3) Bob subscribes to Premium (cap becomes 300)
        subscriptionService.subscribePremium(BOB);

        System.out.println("=== Dev data loaded. ALICE=" + ALICE + " BOB=" + BOB + " CHARLIE=" + CHARLIE);
    }
}
