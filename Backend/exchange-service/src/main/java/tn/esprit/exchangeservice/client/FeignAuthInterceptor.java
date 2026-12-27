package tn.esprit.exchangeservice.client;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.OAuth2AuthorizationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.stereotype.Component;

/**
 * Les appels Feign utilisent le token du service (client Keycloak "campusshare-internal",
 * rôle SERVICE) et non celui de l'utilisateur, qui n'a pas le droit de lire le compte
 * d'un autre ni de bloquer des crédits. Le token est réutilisé jusqu'à son expiration.
 */
@Component
public class FeignAuthInterceptor implements RequestInterceptor {

    private static final OAuth2AuthorizeRequest SERVICE_TOKEN =
            OAuth2AuthorizeRequest.withClientRegistrationId("internal").principal("exchange").build();

    private final AuthorizedClientServiceOAuth2AuthorizedClientManager clientManager;

    public FeignAuthInterceptor(ClientRegistrationRepository registrations, OAuth2AuthorizedClientService clients) {
        this.clientManager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(registrations, clients);
    }

    @Override
    public void apply(RequestTemplate template) {
        OAuth2AuthorizedClient client = clientManager.authorize(SERVICE_TOKEN);
        if (client == null) {
            throw new OAuth2AuthorizationException(new OAuth2Error("client_not_authorized"));
        }
        template.header(HttpHeaders.AUTHORIZATION, "Bearer " + client.getAccessToken().getTokenValue());
    }
}
