package tn.esprit.loanservice.service;

import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import tn.esprit.loanservice.client.CatalogueClient;
import tn.esprit.loanservice.client.CreditClient;
import tn.esprit.loanservice.client.UserClient;
import tn.esprit.loanservice.client.dto.ListingDto;
import tn.esprit.loanservice.client.dto.UserDto;
import tn.esprit.loanservice.client.dto.WalletDto;
import tn.esprit.loanservice.exception.PaymentRequiredException;
import tn.esprit.loanservice.exception.ResourceNotFoundException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RemoteDataServiceTest {

    private static final String LISTING = "665f1c2ab7e4d91234567890"; // ObjectId MongoDB
    private static final UUID BORROWER = new UUID(0, 1);
    private static final UUID LENDER = new UUID(0, 2);

    @Mock CatalogueClient catalogue;
    @Mock UserClient users;
    @Mock CreditClient credits;
    RemoteDataService service;

    @BeforeEach
    void setUp() {
        service = new RemoteDataService(catalogue, users, credits);
        listing("ITEM", "AVAILABLE", 5);
        when(users.findById(1)).thenReturn(new UserDto(1L, "a@esprit.tn", true, true));
        when(users.findById(2)).thenReturn(new UserDto(2L, "b@esprit.tn", true, true));
        balance(5);
    }

    @Test
    void accepteQuandToutesLesReglesSontRespectees() {
        assertThatCode(this::check).doesNotThrowAnyException();
    }

    @Test
    void refuseUneAnnonceInexistante() {
        when(catalogue.findById(LISTING)).thenThrow(mock(FeignException.NotFound.class));
        assertThatThrownBy(this::check).isInstanceOf(ResourceNotFoundException.class).hasMessageContaining(LISTING);
    }

    @Test
    void refuseUneAnnonceDejaPretee() {
        listing("ITEM", "ON_LOAN", 5);
        assertThatThrownBy(this::check).isInstanceOf(IllegalStateException.class).hasMessageContaining("ON_LOAN");
    }

    @Test
    void refuseUneCompetence() {
        listing("SKILL", "AVAILABLE", 5);
        assertThatThrownBy(this::check).isInstanceOf(IllegalStateException.class).hasMessageContaining("SKILL");
    }

    @Test
    void refuseUnUtilisateurInexistant() {
        when(users.findById(2)).thenThrow(mock(FeignException.NotFound.class));
        assertThatThrownBy(this::check).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void refuseUnUuidHorsConventionSansAppelerUserService() {
        UUID unknown = UUID.fromString("33333333-3333-3333-3333-333333333333");
        assertThatThrownBy(() -> service.findUser(unknown)).isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(users);
    }

    @Test
    void refuseUnCompteDesactive() {
        when(users.findById(1)).thenReturn(new UserDto(1L, "a@esprit.tn", true, false));
        assertThatThrownBy(this::check).isInstanceOf(IllegalStateException.class).hasMessageContaining("emprunteur");
    }

    @Test
    void refuseSiLesCreditsSontInsuffisants() {
        balance(4);
        assertThatThrownBy(this::check).isInstanceOf(PaymentRequiredException.class);
    }

    @Test
    void neConsultePasLesCreditsPourUnPretGratuit() {
        listing("ITEM", "AVAILABLE", null);
        check();
        verifyNoInteractions(credits);
    }

    private void check() {
        service.checkLoanAllowed(LISTING, BORROWER, LENDER);
    }

    private void listing(String type, String status, Integer price) {
        when(catalogue.findById(any())).thenReturn(new ListingDto(LISTING, type, "Calculatrice", null, "2", price, status));
    }

    private void balance(int available) {
        when(credits.findWallet(BORROWER)).thenReturn(new WalletDto(UUID.randomUUID(), BORROWER, available, 0, 100));
    }
}
