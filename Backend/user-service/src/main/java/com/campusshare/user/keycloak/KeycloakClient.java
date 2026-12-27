package com.campusshare.user.keycloak;

import com.campusshare.user.entity.Role;
import com.campusshare.user.exception.EmailAlreadyUsedException;
import com.campusshare.user.exception.EmailNotVerifiedException;
import com.campusshare.user.exception.InvalidRequestException;
import com.campusshare.user.exception.KeycloakException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Seul point de contact avec l'API REST de Keycloak : connexion des utilisateurs
 * et administration des comptes (via le compte de service "user-service").
 */
@Component
public class KeycloakClient {

    private static final ParameterizedTypeReference<Map<String, Object>> JSON_OBJECT =
            new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<List<Map<String, Object>>> JSON_LIST =
            new ParameterizedTypeReference<>() {};

    private final RestClient http;
    private final KeycloakProperties properties;
    private final String tokenUrl;
    private final String logoutUrl;
    private final String usersUrl;

    public KeycloakClient(RestClient keycloakRestClient, KeycloakProperties properties) {
        this.http = keycloakRestClient;
        this.properties = properties;
        String openIdUrl = properties.url() + "/realms/" + properties.realm() + "/protocol/openid-connect";
        this.tokenUrl = openIdUrl + "/token";
        this.logoutUrl = openIdUrl + "/logout";
        this.usersUrl = properties.url() + "/admin/realms/" + properties.realm() + "/users";
    }

    // -------------------------------------------------------------------------
    // Connexion
    // -------------------------------------------------------------------------

    public KeycloakTokens login(String email, String password) {
        return requestUserTokens(
                Map.of("grant_type", "password", "scope", "openid", "username", email, "password", password),
                "Email ou mot de passe incorrect");
    }

    public KeycloakTokens refresh(String refreshToken) {
        return requestUserTokens(
                Map.of("grant_type", "refresh_token", "refresh_token", refreshToken),
                "Session expirée : reconnectez-vous");
    }

    /** Vérifie un mot de passe sans laisser de session ouverte. */
    public boolean isPasswordValid(String email, String password) {
        KeycloakTokens tokens;
        try {
            tokens = login(email, password);
        } catch (BadCredentialsException ex) {
            return false;
        } catch (EmailNotVerifiedException ex) {
            return true; // Keycloak contrôle le mot de passe avant l'état de l'email
        }
        run("fermeture de la session de contrôle", () -> http.post().uri(logoutUrl)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(clientForm(Map.of("refresh_token", tokens.refreshToken())))
                .retrieve()
                .toBodilessEntity());
        return true;
    }

    private KeycloakTokens requestUserTokens(Map<String, String> parameters, String refusedMessage) {
        return call("obtention d'un token", () -> {
            try {
                return requestTokens(parameters);
            } catch (HttpClientErrorException ex) {
                String body = ex.getResponseBodyAsString();
                if (!body.contains("invalid_grant")) {
                    throw ex; // problème de configuration du client, pas de l'utilisateur
                }
                if (body.contains("Account disabled")) {
                    throw new DisabledException("Compte désactivé");
                }
                if (body.contains("Account is not fully set up")) {
                    throw new EmailNotVerifiedException();
                }
                throw new BadCredentialsException(refusedMessage);
            }
        });
    }

    private KeycloakTokens requestTokens(Map<String, String> parameters) {
        return http.post().uri(tokenUrl)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(clientForm(parameters))
                .retrieve()
                .body(KeycloakTokens.class);
    }

    private MultiValueMap<String, String> clientForm(Map<String, String> parameters) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.setAll(parameters);
        form.set("client_id", properties.clientId());
        form.set("client_secret", properties.clientSecret());
        return form;
    }

    // -------------------------------------------------------------------------
    // Administration des comptes
    // -------------------------------------------------------------------------

    /** Crée le compte et retourne son identifiant Keycloak. */
    public UUID createUser(String email, String password, String firstName, String lastName) {
        Map<String, Object> user = Map.of(
                "username", email,
                "email", email,
                "firstName", firstName,
                "lastName", lastName,
                "enabled", true,
                "emailVerified", false,
                "credentials", List.of(passwordCredential(password)));
        return call("création du compte", () -> {
            try {
                // Keycloak répond avec l'adresse du nouveau compte : .../users/{id}
                String location = admin(HttpMethod.POST, "", user)
                        .toBodilessEntity().getHeaders().getFirst("Location");
                return UUID.fromString(location.substring(location.lastIndexOf('/') + 1));
            } catch (HttpClientErrorException.Conflict ex) {
                throw new EmailAlreadyUsedException(email);
            } catch (HttpClientErrorException.BadRequest ex) {
                throw new InvalidRequestException("Nom, email ou mot de passe refusé par Keycloak");
            }
        });
    }

    /** Indique si le compte existe encore et n'est pas désactivé dans Keycloak. */
    public boolean isEnabled(UUID id) {
        return call("lecture du compte", () -> {
            try {
                return Boolean.TRUE.equals(getUser(id).get("enabled"));
            } catch (HttpClientErrorException.NotFound ex) {
                return false;
            }
        });
    }

    public void sendVerificationEmail(UUID id) {
        run("envoi de l'email de vérification",
                () -> admin(HttpMethod.PUT, "/" + id + "/send-verify-email", null).toBodilessEntity());
    }

    /** Envoie un lien pour choisir un nouveau mot de passe. */
    public void sendPasswordResetEmail(UUID id) {
        run("envoi de l'email de mot de passe",
                () -> admin(HttpMethod.PUT, "/" + id + "/execute-actions-email", List.of("UPDATE_PASSWORD"))
                        .toBodilessEntity());
    }

    /** Change l'email, qui devra être vérifié à nouveau. */
    public void updateEmail(UUID id, String email) {
        run("changement d'email", () -> {
            try {
                updateUser(id, Map.of("username", email, "email", email, "emailVerified", false));
            } catch (HttpClientErrorException.Conflict ex) {
                throw new EmailAlreadyUsedException(email);
            }
        });
    }

    public void setEnabled(UUID id, boolean enabled) {
        run("changement de statut", () -> updateUser(id, Map.of("enabled", enabled)));
    }

    public void resetPassword(UUID id, String password) {
        run("changement de mot de passe", () -> {
            try {
                admin(HttpMethod.PUT, "/" + id + "/reset-password", passwordCredential(password)).toBodilessEntity();
            } catch (HttpClientErrorException.BadRequest ex) {
                throw new InvalidRequestException("Nouveau mot de passe refusé par Keycloak");
            }
        });
    }

    /** Ferme toutes les sessions : les refresh tokens deviennent inutilisables. */
    public void logout(UUID id) {
        run("fermeture des sessions",
                () -> admin(HttpMethod.POST, "/" + id + "/logout", null).toBodilessEntity());
    }

    /** Donne ou retire le rôle ADMIN ; le rôle USER est attribué par défaut à tous. */
    public void setRole(UUID id, Role role) {
        run("changement de rôle", () -> {
            String mappings = "/" + id + "/role-mappings/realm";
            boolean grant = role == Role.ADMIN;
            List<Map<String, Object>> adminRole =
                    admin(HttpMethod.GET, grant ? mappings + "/available" : mappings, null)
                            .body(JSON_LIST).stream()
                            .filter(candidate -> Role.ADMIN.name().equals(candidate.get("name")))
                            .toList();
            if (!adminRole.isEmpty()) {
                admin(grant ? HttpMethod.POST : HttpMethod.DELETE, mappings, adminRole).toBodilessEntity();
            }
        });
    }

    public void deleteUser(UUID id) {
        run("suppression du compte", () -> {
            try {
                admin(HttpMethod.DELETE, "/" + id, null).toBodilessEntity();
            } catch (HttpClientErrorException.NotFound ex) {
                // déjà supprimé : le résultat voulu est atteint
            }
        });
    }

    // -------------------------------------------------------------------------
    // Outils internes
    // -------------------------------------------------------------------------

    private Map<String, Object> getUser(UUID id) {
        return admin(HttpMethod.GET, "/" + id, null).body(JSON_OBJECT);
    }

    /** Keycloak peut effacer les champs absents : on repart donc de la fiche actuelle. */
    private void updateUser(UUID id, Map<String, Object> changes) {
        Map<String, Object> user = getUser(id);
        user.putAll(changes);
        admin(HttpMethod.PUT, "/" + id, user).toBodilessEntity();
    }

    private RestClient.ResponseSpec admin(HttpMethod method, String path, Object body) {
        String serviceToken = requestTokens(Map.of("grant_type", "client_credentials")).accessToken();
        RestClient.RequestBodySpec request = http.method(method)
                .uri(usersUrl + path)
                .headers(headers -> headers.setBearerAuth(serviceToken));
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).body(body);
        }
        return request.retrieve();
    }

    private static Map<String, Object> passwordCredential(String password) {
        return Map.of("type", "password", "value", password, "temporary", false);
    }

    private static void run(String action, Runnable request) {
        call(action, () -> {
            request.run();
            return null;
        });
    }

    private static <T> T call(String action, Supplier<T> request) {
        try {
            return request.get();
        } catch (RestClientException ex) {
            throw new KeycloakException("Échec Keycloak : " + action, ex);
        }
    }
}
