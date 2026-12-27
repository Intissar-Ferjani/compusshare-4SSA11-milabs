package com.campusshare.user.security;

import com.campusshare.user.entity.User;
import com.campusshare.user.service.AccountSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Transforme un token Keycloak déjà validé en utilisateur Spring Security.
 * Le nom de l'authentification est l'UUID du compte. Le rôle et le statut viennent
 * de la base : une désactivation ou un retrait de rôle s'applique donc immédiatement.
 *
 * Un autre microservice (client "campusshare-internal") n'a pas de compte local : il reçoit
 * seulement le rôle SERVICE, qui permet de lire un compte.
 */
@Component
@RequiredArgsConstructor
public class KeycloakJwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private static final String SERVICE = "SERVICE";

    private final AccountSyncService accountSyncService;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        if (isServiceToken(jwt)) {
            return new JwtAuthenticationToken(
                    jwt, AuthorityUtils.createAuthorityList("ROLE_" + SERVICE), jwt.getSubject());
        }
        User user = accountSyncService.resolve(jwt);
        return new JwtAuthenticationToken(
                jwt,
                AuthorityUtils.createAuthorityList("ROLE_" + user.getRole()),
                user.getId().toString());
    }

    private static boolean isServiceToken(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        return jwt.getClaimAsString("email") == null
                && realmAccess != null
                && realmAccess.get("roles") instanceof List<?> roles
                && roles.contains(SERVICE);
    }
}
