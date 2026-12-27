package com.campusshare.user.keycloak;

import com.campusshare.user.entity.Role;
import com.campusshare.user.exception.EmailAlreadyUsedException;
import com.campusshare.user.exception.EmailNotVerifiedException;
import com.campusshare.user.exception.InvalidRequestException;
import com.campusshare.user.exception.KeycloakException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.ResponseActions;
import org.springframework.test.web.client.response.DefaultResponseCreator;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

/** Requêtes envoyées à Keycloak et traduction de ses réponses. */
class KeycloakClientTests {

    private static final String TOKEN_URL = "http://kc/realms/campusshare/protocol/openid-connect/token";
    private static final String USERS_URL = "http://kc/admin/realms/campusshare/users";
    private static final UUID ID = UUID.randomUUID();

    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final KeycloakClient client = new KeycloakClient(
            builder.build(), new KeycloakProperties("http://kc", "campusshare", "user-service", "secret"));

    @Test
    void traduitLesRefusDeConnexion() {
        refuseLogin("Invalid user credentials");
        refuseLogin("Account disabled");
        refuseLogin("Account is not fully set up");

        assertThatThrownBy(() -> client.login("a@b.tn", "x")).isInstanceOf(BadCredentialsException.class);
        assertThatThrownBy(() -> client.login("a@b.tn", "x")).isInstanceOf(DisabledException.class);
        assertThatThrownBy(() -> client.login("a@b.tn", "x")).isInstanceOf(EmailNotVerifiedException.class);
    }

    @Test
    void uneErreurDeConfigurationNEstPasUnMauvaisMotDePasse() {
        server.expect(requestTo(TOKEN_URL)).andRespond(withStatus(HttpStatus.UNAUTHORIZED)
                .contentType(MediaType.APPLICATION_JSON).body("{\"error\":\"invalid_client\"}"));
        assertThatThrownBy(() -> client.login("a@b.tn", "x")).isInstanceOf(KeycloakException.class);
    }

    @Test
    void laCreationRenvoieLIdentifiantKeycloak() {
        admin(HttpMethod.POST, "").andRespond(withCreatedEntity(URI.create(USERS_URL + "/" + ID)));
        assertThat(client.createUser("a@b.tn", "Passw0rd1", "A", "B")).isEqualTo(ID);
        nextScenario();

        admin(HttpMethod.POST, "").andRespond(withStatus(HttpStatus.CONFLICT));
        assertThatThrownBy(() -> client.createUser("a@b.tn", "Passw0rd1", "A", "B"))
                .isInstanceOf(EmailAlreadyUsedException.class);
    }

    @Test
    void desDonneesRefuseesParKeycloakNeSontPasUnePanne() {
        admin(HttpMethod.POST, "").andRespond(withStatus(HttpStatus.BAD_REQUEST));
        assertThatThrownBy(() -> client.createUser("a@b.tn", "Passw0rd1", "<A>", "B"))
                .isInstanceOf(InvalidRequestException.class);
        nextScenario();

        admin(HttpMethod.PUT, "/" + ID + "/reset-password").andRespond(withStatus(HttpStatus.BAD_REQUEST));
        assertThatThrownBy(() -> client.resetPassword(ID, "Passw0rd1")).isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void leControleDuMotDePasseFermeSaSession() {
        server.expect(requestTo(TOKEN_URL)).andRespond(json("{\"access_token\":\"a\",\"refresh_token\":\"r\"}"));
        server.expect(requestTo(TOKEN_URL.replace("/token", "/logout"))).andRespond(withNoContent());
        assertThat(client.isPasswordValid("a@b.tn", "bon")).isTrue();
        nextScenario();

        refuseLogin("Invalid user credentials");
        assertThat(client.isPasswordValid("a@b.tn", "faux")).isFalse();
        nextScenario();

        refuseLogin("Account is not fully set up"); // mot de passe correct, email pas encore vérifié
        assertThat(client.isPasswordValid("a@b.tn", "bon")).isTrue();
        server.verify();
    }

    @Test
    void lEmailDeMotDePasseDemandeUnNouveauMotDePasse() {
        admin(HttpMethod.PUT, "/" + ID + "/execute-actions-email")
                .andExpect(content().json("[\"UPDATE_PASSWORD\"]")).andRespond(withNoContent());
        client.sendPasswordResetEmail(ID);
        server.verify();
    }

    @Test
    void uneModificationConserveLesAutresChamps() {
        admin(HttpMethod.GET, "/" + ID).andRespond(json("{\"firstName\":\"Alice\",\"enabled\":true}"));
        admin(HttpMethod.PUT, "/" + ID)
                .andExpect(content().json("{\"firstName\":\"Alice\",\"enabled\":false}"))
                .andRespond(withNoContent());
        client.setEnabled(ID, false);
        server.verify();
    }

    @Test
    void donneEtRetireLeRoleAdmin() {
        String roles = "[{\"id\":\"1\",\"name\":\"USER\"},{\"id\":\"2\",\"name\":\"ADMIN\"}]";
        String onlyAdmin = "[{\"id\":\"2\",\"name\":\"ADMIN\"}]";
        String mappings = "/" + ID + "/role-mappings/realm";
        admin(HttpMethod.GET, mappings + "/available").andRespond(json(roles));
        admin(HttpMethod.POST, mappings).andExpect(content().json(onlyAdmin, true)).andRespond(withNoContent());
        client.setRole(ID, Role.ADMIN);
        nextScenario();

        admin(HttpMethod.GET, mappings).andRespond(json(roles));
        admin(HttpMethod.DELETE, mappings).andExpect(content().json(onlyAdmin, true)).andRespond(withNoContent());
        client.setRole(ID, Role.USER);
        server.verify();
    }

    @Test
    void unCompteAbsentEstConsidereSupprime() {
        admin(HttpMethod.GET, "/" + ID).andRespond(withStatus(HttpStatus.NOT_FOUND));
        assertThat(client.isEnabled(ID)).isFalse();
        nextScenario();
        admin(HttpMethod.DELETE, "/" + ID).andRespond(withStatus(HttpStatus.NOT_FOUND));
        client.deleteUser(ID);
        server.verify();
    }

    private void nextScenario() {
        server.verify();
        server.reset();
    }

    private void refuseLogin(String description) {
        server.expect(requestTo(TOKEN_URL)).andRespond(withStatus(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"error\":\"invalid_grant\",\"error_description\":\"" + description + "\"}"));
    }

    /** Toute opération d'administration commence par obtenir le token du compte de service. */
    private ResponseActions admin(HttpMethod method, String path) {
        server.expect(requestTo(TOKEN_URL)).andRespond(json("{\"access_token\":\"service\",\"expires_in\":60}"));
        return server.expect(requestTo(USERS_URL + path))
                .andExpect(method(method))
                .andExpect(header("Authorization", "Bearer service"));
    }

    private static DefaultResponseCreator json(String body) {
        return withSuccess(body, MediaType.APPLICATION_JSON);
    }
}
