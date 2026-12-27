package com.campusshare.user;

import com.campusshare.user.config.RabbitConfig;
import com.campusshare.user.entity.Role;
import com.campusshare.user.event.UserEvent;
import com.campusshare.user.event.UserSuspendedConsumer;
import com.campusshare.user.event.UserSuspendedEvent;
import com.campusshare.user.exception.KeycloakException;
import com.campusshare.user.keycloak.KeycloakClient;
import com.campusshare.user.keycloak.KeycloakTokens;
import com.campusshare.user.repository.ProfileRepository;
import com.campusshare.user.repository.UserRepository;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Règles d'accès et cycle de vie des comptes, de la requête HTTP jusqu'à la base. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserServiceSecurityTests {

    private static final SecretKey KEY =
            new SecretKeySpec("cle-de-test-de-32-octets-minimum!!".getBytes(), "HmacSHA256");

    /** Remplace la vérification des signatures Keycloak par une clé connue du test. */
    @TestConfiguration
    static class TestTokens {
        @Bean
        JwtDecoder jwtDecoder() {
            return NimbusJwtDecoder.withSecretKey(KEY).build();
        }
    }

    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired ProfileRepository profiles;
    @Autowired UserSuspendedConsumer suspendedConsumer;
    @MockBean KeycloakClient keycloak;
    @MockBean RabbitTemplate rabbit;

    private UUID alice;
    private UUID bob;
    private String aliceToken;
    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        users.deleteAll();
        when(keycloak.isEnabled(any())).thenReturn(true);
        alice = register("alice@esprit.tn");
        bob = register("bob@esprit.tn");
        aliceToken = token(alice, "alice@esprit.tn", Instant.now(), "USER");
        adminToken = token(UUID.randomUUID(), "admin@esprit.tn", Instant.now(), "USER", "ADMIN");
    }

    // ---------------------------------------------------------------- accès

    @Test
    void sansTokenOuAvecUnTokenInvalide_401() throws Exception {
        mvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
        call(get("/api/users/me"), "n.importe.quoi", null).andExpect(status().isUnauthorized());
    }

    @Test
    void unUtilisateurNePeutNiLireNiModifierLeCompteDUnAutre() throws Exception {
        call(get("/api/users/" + bob), aliceToken, null).andExpect(status().isForbidden());
        call(put("/api/users/" + bob), aliceToken, "{\"password\":\"Pirate123\"}").andExpect(status().isForbidden());
        verify(keycloak, never()).resetPassword(any(), anyString());
    }

    @Test
    void unUtilisateurNePeutPasSeDonnerLeRoleAdmin() throws Exception {
        call(put("/api/users/" + alice), aliceToken, "{\"role\":\"ADMIN\"}").andExpect(status().isForbidden());
        assertThat(users.findById(alice).orElseThrow().getRole()).isEqualTo(Role.USER);
        verify(keycloak, never()).setRole(any(), any());
    }

    @Test
    void lesRoutesAdminSontFermeesAuxUtilisateurs() throws Exception {
        call(get("/api/users"), aliceToken, null).andExpect(status().isForbidden());
        call(get("/api/profiles"), aliceToken, null).andExpect(status().isForbidden());
        call(delete("/api/users/" + bob), aliceToken, null).andExpect(status().isForbidden());
        call(patch("/api/users/" + bob + "/status?active=false"), aliceToken, null).andExpect(status().isForbidden());
        call(delete("/api/profiles/" + bob), aliceToken, null).andExpect(status().isForbidden());
        call(get("/actuator/metrics"), aliceToken, null).andExpect(status().isForbidden());
        call(get("/api/users"), adminToken, null).andExpect(status().isOk());
    }

    @Test
    void leProprietaireGereSonCompte() throws Exception {
        call(get("/api/users/me"), aliceToken, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(alice.toString()));
        when(keycloak.isPasswordValid("alice@esprit.tn", "Passw0rd1")).thenReturn(true);
        call(put("/api/users/" + alice), aliceToken,
                "{\"password\":\"Nouveau123\",\"currentPassword\":\"Passw0rd1\"}").andExpect(status().isOk());
        verify(keycloak).resetPassword(alice, "Nouveau123");
        verify(keycloak).logout(alice);
    }

    // ---------------------------------------------------------------- cycle de vie

    @Test
    void unCompteDesactivePerdImmediatementLAcces() throws Exception {
        call(patch("/api/users/" + alice + "/status?active=false"), adminToken, null).andExpect(status().isOk());

        call(get("/api/users/me"), aliceToken, null).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Compte désactivé"));
        verify(keycloak).setEnabled(alice, false);
        verify(keycloak).logout(alice);
    }

    @Test
    void laSuppressionEffaceTout_etLAncienTokenNeRecreePasLeCompte() throws Exception {
        call(delete("/api/users/" + alice), adminToken, null).andExpect(status().isNoContent());
        verify(keycloak).deleteUser(alice);
        assertThat(profiles.findByUserId(alice)).isEmpty();

        when(keycloak.isEnabled(alice)).thenReturn(false);
        call(get("/api/users/me"), aliceToken, null).andExpect(status().isUnauthorized());
        assertThat(users.existsById(alice)).isFalse();
    }

    @Test
    void siKeycloakEchoue_laBaseEstAnnulee() throws Exception {
        doThrow(new KeycloakException("panne", null)).when(keycloak).deleteUser(alice);
        call(delete("/api/users/" + alice), adminToken, null).andExpect(status().isServiceUnavailable());
        assertThat(users.existsById(alice)).isTrue();
        assertThat(profiles.findByUserId(alice)).isPresent();
    }

    @Test
    void siLEmailNePartPas_lInscriptionEstAnnuleePartout() throws Exception {
        UUID id = UUID.randomUUID();
        when(keycloak.createUser(anyString(), anyString(), anyString(), anyString())).thenReturn(id);
        doThrow(new KeycloakException("smtp", null)).when(keycloak).sendVerificationEmail(id);
        call(post("/api/auth/register"), null, registration("carl@esprit.tn"))
                .andExpect(status().isServiceUnavailable());
        verify(keycloak).deleteUser(id);
        assertThat(users.existsById(id)).isFalse();
    }

    @Test
    void apresUnChangementDEmail_leTokenResteLieAuMemeCompte() throws Exception {
        when(keycloak.isPasswordValid("alice@esprit.tn", "Passw0rd1")).thenReturn(true);
        call(put("/api/users/" + alice), aliceToken,
                "{\"email\":\"Alice2@esprit.tn\",\"currentPassword\":\"Passw0rd1\"}").andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("alice2@esprit.tn"))
                .andExpect(jsonPath("$.verified").value(false));
        register("alice@esprit.tn"); // quelqu'un d'autre reprend l'ancienne adresse

        call(get("/api/users/me"), aliceToken, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(alice.toString()))
                .andExpect(jsonPath("$.email").value("alice2@esprit.tn"));
    }

    @Test
    void unRetraitDeRoleSAppliqueAuxTokensDejaEmis() throws Exception {
        UUID admin2 = UUID.randomUUID();
        String token2 = token(admin2, "admin2@esprit.tn", Instant.now(), "ADMIN");
        call(get("/api/users"), token2, null).andExpect(status().isOk());

        call(put("/api/users/" + admin2), adminToken, "{\"role\":\"USER\"}").andExpect(status().isOk());

        call(get("/api/users"), token2, null).andExpect(status().isForbidden());
        verify(keycloak).setRole(admin2, Role.USER);
    }

    @Test
    void unTokenPlusRecentReporteLesChangementsFaitsDansKeycloak() throws Exception {
        String newer = token(alice, "alice@esprit.tn", Instant.now().plusSeconds(5), "ADMIN");
        call(get("/api/users/me"), newer, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.verified").value(true));
    }

    @Test
    void unTokenDeServiceSansEmailEstRefuse() throws Exception {
        call(get("/api/users/me"), token(UUID.randomUUID(), null, Instant.now(), "USER"), null)
                .andExpect(status().isUnauthorized());
    }

    // ---------------------------------------------------------------- connexion et profils

    @Test
    void laConnexionRenvoieLesTokensKeycloak() throws Exception {
        when(keycloak.login("alice@esprit.tn", "Passw0rd1"))
                .thenReturn(new KeycloakTokens(aliceToken, "refresh", 300));
        call(post("/api/auth/login"), null, "{\"email\":\"ALICE@esprit.tn\",\"password\":\"Passw0rd1\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(aliceToken))
                .andExpect(jsonPath("$.refreshToken").value("refresh"))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    void unProfilSupprimePeutEtreRecree() throws Exception {
        call(delete("/api/profiles/" + alice), adminToken, null).andExpect(status().isNoContent());
        call(get("/api/profiles/me"), aliceToken, null).andExpect(status().isNotFound());
        call(put("/api/profiles/me"), aliceToken, "{\"firstName\":\"Alice\",\"lastName\":\"B\","
                + "\"university\":\"ESPRIT\",\"field\":\"Info\",\"level\":\"4\"}").andExpect(status().isOk());
        call(get("/api/profiles/" + alice), aliceToken, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(alice.toString()));
    }

    // ---------------------------------------------------------------- mot de passe et emails

    @Test
    void sansLeMotDePasseActuel_leProprietaireNeChangeNiEmailNiMotDePasse() throws Exception {
        String[] requests = {
                "{\"password\":\"Nouveau123\"}",
                "{\"email\":\"pirate@esprit.tn\"}",
                "{\"password\":\"Nouveau123\",\"currentPassword\":\"faux\"}"};
        for (String json : requests) {
            call(put("/api/users/" + alice), aliceToken, json).andExpect(status().isBadRequest());
        }
        verify(keycloak, never()).resetPassword(any(), anyString());
        verify(keycloak, never()).updateEmail(any(), anyString());
        assertThat(users.findById(alice).orElseThrow().getEmail()).isEqualTo("alice@esprit.tn");
    }

    @Test
    void unAdminChangeLeMotDePasseDUnAutreSansLeConnaitre() throws Exception {
        call(put("/api/users/" + alice), adminToken, "{\"password\":\"Nouveau123\"}").andExpect(status().isOk());
        verify(keycloak).resetPassword(alice, "Nouveau123");
    }

    @Test
    void leRenvoiDEmailEstLimiteEtNeReveleRien() throws Exception {
        String json = "{\"email\":\"ALICE@esprit.tn\"}";
        call(post("/api/auth/resend-verification"), null, json).andExpect(status().isAccepted());
        call(post("/api/auth/resend-verification"), null, json).andExpect(status().isAccepted());
        verify(keycloak, times(2)).sendVerificationEmail(alice); // inscription + un seul renvoi

        call(get("/api/users/me"), token(bob, "bob@esprit.tn", Instant.now().plusSeconds(5), "USER"), null);
        for (String email : List.of("bob@esprit.tn", "inconnu@esprit.tn")) {
            call(post("/api/auth/resend-verification"), null, "{\"email\":\"" + email + "\"}")
                    .andExpect(status().isAccepted());
        }
        verify(keycloak, times(1)).sendVerificationEmail(bob); // déjà vérifié : inscription seulement
    }

    @Test
    void motDePasseOublie_envoieUnLienSaufAuCompteDesactive() throws Exception {
        call(patch("/api/users/" + bob + "/status?active=false"), adminToken, null).andExpect(status().isOk());
        for (String email : List.of("alice@esprit.tn", "bob@esprit.tn", "inconnu@esprit.tn")) {
            call(post("/api/auth/forgot-password"), null, "{\"email\":\"" + email + "\"}")
                    .andExpect(status().isAccepted());
        }
        verify(keycloak).sendPasswordResetEmail(alice);
        verify(keycloak, never()).sendPasswordResetEmail(bob);
    }

    // ---------------------------------------------------------------- dernier administrateur

    @Test
    void leDernierAdminNePeutPasEtreRetire() throws Exception {
        call(get("/api/users/me"), adminToken, null).andExpect(status().isOk());
        UUID admin = users.findByEmail("admin@esprit.tn").orElseThrow().getId();

        call(delete("/api/users/" + admin), adminToken, null).andExpect(status().isConflict());
        call(patch("/api/users/" + admin + "/status?active=false"), adminToken, null).andExpect(status().isConflict());
        call(put("/api/users/" + admin), adminToken, "{\"role\":\"USER\"}").andExpect(status().isConflict());
        verify(keycloak, never()).deleteUser(admin);

        call(put("/api/users/" + alice), adminToken, "{\"role\":\"ADMIN\"}").andExpect(status().isOk());
        call(delete("/api/users/" + admin), adminToken, null).andExpect(status().isNoContent());
    }

    // ---------------------------------------------------------------- autres microservices

    @Test
    void unMicroserviceLitUnCompteMaisNeModifieRien() throws Exception {
        String service = token(UUID.randomUUID(), null, Instant.now(), "SERVICE");
        call(get("/api/users/" + alice), service, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("alice@esprit.tn"))
                .andExpect(jsonPath("$.firstName").value("Prénom"))
                .andExpect(jsonPath("$.active").value(true));
        call(get("/api/users/" + UUID.randomUUID()), service, null).andExpect(status().isNotFound());
        call(get("/api/users"), service, null).andExpect(status().isForbidden());
        call(put("/api/users/" + alice), service, "{\"password\":\"Pirate123\"}").andExpect(status().isForbidden());
        call(delete("/api/users/" + alice), service, null).andExpect(status().isForbidden());
    }

    @Test
    void lInscriptionPuisLaVerificationSontPublieesUneSeuleFois() throws Exception {
        assertThat(published(RabbitConfig.RK_REGISTERED, alice)).singleElement()
                .satisfies(event -> assertThat(event.firstName()).isEqualTo("Prénom"));
        assertThat(published(RabbitConfig.RK_VERIFIED, alice)).isEmpty();

        for (int seconds : new int[]{5, 10}) {
            call(get("/api/users/me"), token(alice, "alice@esprit.tn", Instant.now().plusSeconds(seconds), "USER"), null)
                    .andExpect(status().isOk());
        }
        // Un nouvel email à vérifier ne redonne pas les crédits de bienvenue
        call(put("/api/users/" + alice), adminToken, "{\"email\":\"alice2@esprit.tn\"}").andExpect(status().isOk());
        call(get("/api/users/me"), token(alice, "alice2@esprit.tn", Instant.now().plusSeconds(20), "USER"), null)
                .andExpect(jsonPath("$.verified").value(true));
        assertThat(published(RabbitConfig.RK_VERIFIED, alice)).hasSize(1);
    }

    @Test
    void uneInscriptionAnnuleeNePublieRien() throws Exception {
        UUID id = UUID.randomUUID();
        when(keycloak.createUser(eq("carl@esprit.tn"), anyString(), anyString(), anyString())).thenReturn(id);
        doThrow(new KeycloakException("smtp", null)).when(keycloak).sendVerificationEmail(id);
        call(post("/api/auth/register"), null, registration("carl@esprit.tn"));
        assertThat(published(RabbitConfig.RK_REGISTERED, id)).isEmpty();
    }

    @Test
    void sansRabbitMQ_lInscriptionReussitQuandMeme() throws Exception {
        doThrow(new AmqpConnectException(null)).when(rabbit).convertAndSend(anyString(), anyString(), any(Object.class));
        assertThat(users.existsById(register("carl@esprit.tn"))).isTrue();
    }

    @Test
    void uneSuspensionParLaModerationDesactiveLeCompte() throws Exception {
        suspendedConsumer.onUserSuspended(new UserSuspendedEvent("USER_SUSPENDED", alice, "abus", Instant.now()));
        call(get("/api/users/me"), aliceToken, null).andExpect(status().isUnauthorized());
        verify(keycloak).setEnabled(alice, false);
        verify(keycloak).logout(alice);
    }

    // ---------------------------------------------------------------- codes d'erreur

    @Test
    void lesErreursDuClientNeSontPasDes500() throws Exception {
        call(post("/api/auth/login"), null, "{cassé").andExpect(status().isBadRequest());
        call(get("/api/profiles/123"), aliceToken, null).andExpect(status().isBadRequest());
        call(patch("/api/users/" + bob + "/status"), adminToken, null).andExpect(status().isBadRequest());
        call(get("/api/inconnu"), aliceToken, null).andExpect(status().isNotFound());
        call(delete("/api/auth/login"), null, null).andExpect(status().isMethodNotAllowed());
        call(post("/api/auth/register"), null, registration("bob@esprit.tn")).andExpect(status().isConflict());
        call(post("/api/auth/register"), null, registration("carl@esprit.tn").replace("Prénom", "x".repeat(256)))
                .andExpect(status().isBadRequest());
        call(post("/api/auth/register"), null, "{}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isNotEmpty());
    }

    @Test
    void laDocumentationEtLaSanteSontPubliques() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.servers[0].url").value("http://localhost:5000"));
    }

    // ---------------------------------------------------------------- outils

    private UUID register(String email) throws Exception {
        UUID id = UUID.randomUUID();
        when(keycloak.createUser(eq(email), anyString(), anyString(), anyString())).thenReturn(id);
        call(post("/api/auth/register"), null, registration(email)).andExpect(status().isCreated());
        return id;
    }

    private List<UserEvent> published(String routingKey, UUID userId) {
        ArgumentCaptor<Object> events = ArgumentCaptor.forClass(Object.class);
        verify(rabbit, atLeast(0)).convertAndSend(eq(RabbitConfig.USER_EXCHANGE), eq(routingKey), events.capture());
        return events.getAllValues().stream().map(UserEvent.class::cast)
                .filter(event -> event.userId().equals(userId)).toList();
    }

    private static String registration(String email) {
        return "{\"email\":\"" + email + "\",\"password\":\"Passw0rd1\",\"firstName\":\"Prénom\","
                + "\"lastName\":\"Nom\",\"university\":\"ESPRIT\",\"field\":\"Info\",\"level\":\"4\"}";
    }

    private ResultActions call(MockHttpServletRequestBuilder request, String token, String json) throws Exception {
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (json != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mvc.perform(request);
    }

    private static String token(UUID id, String email, Instant issuedAt, String... roles) {
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .subject(id.toString())
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plusSeconds(300))
                .claim("email_verified", true)
                .claim("realm_access", Map.of("roles", List.of(roles)));
        if (email != null) {
            claims.claim("email", email);
        }
        return new NimbusJwtEncoder(new ImmutableSecret<>(KEY)).encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims.build())).getTokenValue();
    }
}
