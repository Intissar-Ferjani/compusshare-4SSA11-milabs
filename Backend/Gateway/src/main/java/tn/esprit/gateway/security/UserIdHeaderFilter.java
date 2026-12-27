package tn.esprit.gateway.security;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Optional;

/**
 * Indique aux microservices qui appelle, via l'en-tête X-User-Id.
 * La valeur envoyée par le client est toujours supprimée ; seule celle du token est transmise.
 */
@Component
public class UserIdHeaderFilter implements GlobalFilter, Ordered {

    static final String USER_HEADER = "X-User-Id";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return exchange.getPrincipal()
                .ofType(JwtAuthenticationToken.class)
                .map(authentication -> Optional.of(authentication.getName()))
                .defaultIfEmpty(Optional.empty())
                .flatMap(userId -> chain.filter(withUserId(exchange, userId)));
    }

    private static ServerWebExchange withUserId(ServerWebExchange exchange, Optional<String> userId) {
        return exchange.mutate()
                .request(request -> request.headers(headers -> {
                    headers.remove(USER_HEADER);
                    userId.ifPresent(id -> headers.set(USER_HEADER, id));
                }))
                .build();
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
