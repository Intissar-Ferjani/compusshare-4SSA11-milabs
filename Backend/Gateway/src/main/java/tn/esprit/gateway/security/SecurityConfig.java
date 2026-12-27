package tn.esprit.gateway.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/** Seuls les tokens signés par Keycloak passent la gateway, sauf pour les routes publiques. */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    private static final String ADMIN = "ADMIN";

    @Bean
    public SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .logout(ServerHttpSecurity.LogoutSpec::disable)
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                .authorizeExchange(auth -> auth
                        // Public
                        .pathMatchers("/api/auth/**", "/actuator/health").permitAll()
                        .pathMatchers("/swagger-ui.html", "/swagger-ui/**", "/webjars/**",
                                "/v3/api-docs/**", "/*/v3/api-docs/**").permitAll()
                        // Appelé par Stripe, sans token : le service contrôle la signature
                        .pathMatchers(HttpMethod.POST, "/api/payments/webhook").permitAll()

                        // Opérations techniques qui agissent sur le compte de n'importe qui
                        .pathMatchers(HttpMethod.POST, "/api/notifications/**", "/api/wallets/holds/**").hasRole(ADMIN)

                        // Modération : tout le monde peut signaler, seul l'ADMIN traite
                        .pathMatchers("/api/moderation-actions/**").hasRole(ADMIN)
                        .pathMatchers(HttpMethod.POST, "/api/reports/**").authenticated()
                        .pathMatchers("/api/reports/**").hasRole(ADMIN)

                        // Données de référence : lecture pour tous, écriture pour l'ADMIN
                        .pathMatchers(HttpMethod.GET, "/api/categories/**", "/api/badges/**",
                                "/api/user-badges/**", "/api/reputation-scores/**").authenticated()
                        .pathMatchers("/api/categories/**", "/api/badges/**",
                                "/api/user-badges/**", "/api/reputation-scores/**").hasRole(ADMIN)

                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakConverter()))
                        .authenticationEntryPoint((exchange, ex) -> unauthorized(exchange))
                        .accessDeniedHandler((exchange, ex) -> forbidden(exchange)))
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((exchange, ex) -> unauthorized(exchange))
                        .accessDeniedHandler((exchange, ex) -> forbidden(exchange)))
                .build();
    }

    /** Keycloak range les rôles dans realm_access.roles ; Spring attend le préfixe ROLE_. */
    private static Converter<Jwt, Mono<AbstractAuthenticationToken>> keycloakConverter() {
        return jwt -> Mono.just(new JwtAuthenticationToken(jwt, authorities(jwt), jwt.getSubject()));
    }

    private static Collection<GrantedAuthority> authorities(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess == null || !(realmAccess.get("roles") instanceof List<?> roles)) {
            return List.of();
        }
        return roles.stream()
                .<GrantedAuthority>map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .toList();
    }

    private static Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().getHeaders().set(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        return error(exchange, HttpStatus.UNAUTHORIZED, "Token absent, invalide ou expiré");
    }

    private static Mono<Void> forbidden(ServerWebExchange exchange) {
        return error(exchange, HttpStatus.FORBIDDEN, "Accès refusé");
    }

    /** Même format d'erreur que user-service. */
    private static Mono<Void> error(ServerWebExchange exchange, HttpStatus status, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String json = "{\"status\":%d,\"message\":\"%s\",\"timestamp\":\"%s\"}"
                .formatted(status.value(), message, LocalDateTime.now());
        return response.writeWith(Mono.just(
                response.bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8))));
    }
}
