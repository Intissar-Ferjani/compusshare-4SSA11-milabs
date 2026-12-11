package tn.esprit.exchangeservice.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExchangeRequestTest {

    private ExchangeRequest newExchange() {
        return ExchangeRequest.builder()
                .listingId("listing-1")
                .requesterId(UUID.randomUUID())
                .providerId(UUID.randomUUID())
                .type(ExchangeType.HELP)
                .status(ExchangeStatus.PENDING)
                .build();
    }

    @Test
    void lifecycleGoesPendingAcceptedDone() {
        ExchangeRequest e = newExchange();
        e.accept();
        assertThat(e.getStatus()).isEqualTo(ExchangeStatus.ACCEPTED);
        e.complete();
        assertThat(e.getStatus()).isEqualTo(ExchangeStatus.DONE);
    }

    @Test
    void cannotCancelADoneExchange() {
        ExchangeRequest e = newExchange();
        e.accept();
        e.complete();
        assertThatThrownBy(e::cancel).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void cannotAcceptTwice() {
        ExchangeRequest e = newExchange();
        e.accept();
        assertThatThrownBy(e::accept).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void confirmationIsCompleteOnlyWhenBothConfirmed() {
        ExchangeRequest e = newExchange();
        Confirmation c = new Confirmation(UUID.randomUUID());
        c.confirm(e.getRequesterId(), e.getRequesterId(), e.getProviderId());
        assertThat(c.isComplete()).isFalse();
        c.confirm(e.getProviderId(), e.getRequesterId(), e.getProviderId());
        assertThat(c.isComplete()).isTrue();
    }

    @Test
    void availabilityOverlapsSlotInsideItsRange() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 1, 10, 0);
        Availability a = Availability.builder()
                .userId(UUID.randomUUID())
                .start(start)
                .end(start.plusHours(2))
                .build();
        assertThat(a.overlaps(start.plusHours(1))).isTrue();
        assertThat(a.overlaps(start.plusHours(3))).isFalse();
    }
}
