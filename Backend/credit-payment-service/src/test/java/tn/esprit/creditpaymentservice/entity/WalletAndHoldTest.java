package tn.esprit.creditpaymentservice.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WalletAndHoldTest {

    @Test
    void walletRespectsStandardAndPremiumCaps() {
        Wallet w = Wallet.builder()
                .userId(UUID.randomUUID())
                .balance(95)
                .cap(Wallet.STANDARD_CAP)
                .build();

        int added = w.creditWithCap(20);
        assertThat(added).isEqualTo(5);
        assertThat(w.getBalance()).isEqualTo(Wallet.STANDARD_CAP);

        w.upgradeToPremium();
        assertThat(w.getCap()).isEqualTo(Wallet.PREMIUM_CAP);

        int addedPremium = w.creditWithCap(50);
        assertThat(addedPremium).isEqualTo(50);
        assertThat(w.getBalance()).isEqualTo(150);
    }

    @Test
    void walletDebitFailsWhenInsufficientBalance() {
        Wallet w = Wallet.builder()
                .userId(UUID.randomUUID())
                .balance(5)
                .cap(Wallet.STANDARD_CAP)
                .build();

        assertThatThrownBy(() -> w.debit(10)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void holdCanBeTransferredOrReleasedOnlyOnce() {
        Hold h1 = Hold.builder()
                .exchangeId(UUID.randomUUID())
                .walletId(UUID.randomUUID())
                .amount(5)
                .status(HoldStatus.HELD)
                .build();

        h1.transfer();
        assertThat(h1.getStatus()).isEqualTo(HoldStatus.TRANSFERRED);
        assertThatThrownBy(h1::release).isInstanceOf(IllegalStateException.class);

        Hold h2 = Hold.builder()
                .exchangeId(UUID.randomUUID())
                .walletId(UUID.randomUUID())
                .amount(5)
                .status(HoldStatus.HELD)
                .build();

        h2.release();
        assertThat(h2.getStatus()).isEqualTo(HoldStatus.RELEASED);
        assertThatThrownBy(h2::transfer).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void subscriptionActivatesPremiumForOneMonth() {
        Subscription s = Subscription.builder()
                .userId(UUID.randomUUID())
                .plan(SubscriptionPlan.FREE)
                .status(SubscriptionStatus.ACTIVE)
                .build();

        LocalDateTime now = LocalDateTime.of(2026, 11, 29, 12, 0);
        s.activatePremium(now);

        assertThat(s.getPlan()).isEqualTo(SubscriptionPlan.PREMIUM);
        assertThat(s.getStartDate()).isEqualTo(now);
        assertThat(s.getEndDate()).isEqualTo(now.plusMonths(1));
    }
}
