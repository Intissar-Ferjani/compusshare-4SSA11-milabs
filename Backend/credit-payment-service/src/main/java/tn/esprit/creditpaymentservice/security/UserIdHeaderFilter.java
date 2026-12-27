package tn.esprit.creditpaymentservice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

/** Les controllers lisent X-User-Id : sa valeur vient toujours du token, jamais du client. */
class UserIdHeaderFilter extends OncePerRequestFilter {

    private static final String USER_HEADER = "X-User-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authentication instanceof JwtAuthenticationToken ? authentication.getName() : null;
        chain.doFilter(new RequestWithUserId(request, userId), response);
    }

    private static class RequestWithUserId extends HttpServletRequestWrapper {

        private final String userId;

        RequestWithUserId(HttpServletRequest request, String userId) {
            super(request);
            this.userId = userId;
        }

        @Override
        public String getHeader(String name) {
            return USER_HEADER.equalsIgnoreCase(name) ? userId : super.getHeader(name);
        }

        @Override
        public Enumeration<String> getHeaders(String name) {
            if (!USER_HEADER.equalsIgnoreCase(name)) {
                return super.getHeaders(name);
            }
            return userId == null ? Collections.emptyEnumeration() : Collections.enumeration(List.of(userId));
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            List<String> names = new ArrayList<>(Collections.list(super.getHeaderNames()));
            names.removeIf(USER_HEADER::equalsIgnoreCase);
            if (userId != null) {
                names.add(USER_HEADER);
            }
            return Collections.enumeration(names);
        }
    }
}
