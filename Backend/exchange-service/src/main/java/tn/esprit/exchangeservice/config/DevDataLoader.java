package tn.esprit.exchangeservice.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import tn.esprit.exchangeservice.dto.AvailabilityRequest;
import tn.esprit.exchangeservice.dto.ExchangeCreateRequest;
import tn.esprit.exchangeservice.dto.ExchangeResponse;
import tn.esprit.exchangeservice.entity.ExchangeType;
import tn.esprit.exchangeservice.repository.ExchangeRequestRepository;
import tn.esprit.exchangeservice.service.AvailabilityService;
import tn.esprit.exchangeservice.service.ExchangeService;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Dummy data for local testing only. Runs with the "dev" profile
 * (VM option: -Dspring.profiles.active=dev) and only if the table is empty.
 * The "users" are just fixed UUIDs: no User table is needed in this service.
 */
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DevDataLoader implements CommandLineRunner {

    public static final UUID ALICE = UUID.fromString("11111111-1111-1111-1111-111111111111");
    public static final UUID BOB   = UUID.fromString("22222222-2222-2222-2222-222222222222");
    public static final UUID CHARLIE = UUID.fromString("33333333-3333-3333-3333-333333333333");

    private final ExchangeRequestRepository exchangeRepository;
    private final ExchangeService exchangeService;
    private final AvailabilityService availabilityService;

    @Override
    public void run(String... args) {
        if (exchangeRepository.count() > 0) return;

        // 1) PENDING help request: Alice asks Bob
        exchangeService.create(new ExchangeCreateRequest(
                "listing-math-tutoring", BOB, ExchangeType.HELP, false,
                LocalDateTime.now().plusDays(2), 3), ALICE);

        // 2) ACCEPTED urgent (SOS) loan: Charlie asks Bob, Bob accepted
        ExchangeResponse loan = exchangeService.create(new ExchangeCreateRequest(
                "listing-oscilloscope", BOB, ExchangeType.LOAN, true,
                LocalDateTime.now().plusDays(1), 5), CHARLIE);
        exchangeService.accept(loan.id(), BOB);

        // Availabilities for Bob
        LocalDateTime base = LocalDateTime.now().plusDays(1).withHour(14).withMinute(0).withSecond(0).withNano(0);
        availabilityService.create(new AvailabilityRequest(BOB, base, base.plusHours(3)));
        availabilityService.create(new AvailabilityRequest(BOB, base.plusDays(1), base.plusDays(1).plusHours(2)));

        System.out.println("=== Dev data loaded. ALICE=" + ALICE + " BOB=" + BOB + " CHARLIE=" + CHARLIE);
    }
}
