package com.todo.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * Validates RS256 JWTs issued by the standalone auth-server (JWKS-based).
 * Runs before the legacy HS256 JwtAuthFilter; if this filter successfully
 * authenticates, the legacy filter becomes a no-op for that request.
 * Legacy HS256 tokens silently fall through to JwtAuthFilter.
 */
@Slf4j
@Component
public class JwksAuthFilter extends OncePerRequestFilter {

    private static final java.util.Set<String> ALLOWED_ROLES = java.util.Set.of("user", "admin", "guest");

    private final JwtDecoder jwtDecoder;
    private final UserAccessGuard userAccessGuard;
    private final ObjectMapper objectMapper;

    public JwksAuthFilter(JwtDecoder jwtDecoder, UserAccessGuard userAccessGuard, ObjectMapper objectMapper) {
        this.jwtDecoder = jwtDecoder;
        this.userAccessGuard = userAccessGuard;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String token = extractToken(request);
        if (token != null && looksLikeRs256(token)) {
            try {
                Jwt jwt = jwtDecoder.decode(token);
                Long uid = numberClaim(jwt, "uid");
                if (!userAccessGuard.canAccess(uid)) {
                    log.debug("RS256 token rejected for disabled or missing user: {}", uid);
                    chain.doFilter(request, response);
                    return;
                }
                String username = jwt.getClaimAsString("preferred_username");
                if (username == null) username = jwt.getSubject();
                List<String> roles = jwt.getClaimAsStringList("roles");
                List<String> safeRoles = new ArrayList<>();
                if (roles != null) {
                    for (String r : roles) {
                        if (r != null && ALLOWED_ROLES.contains(r.toLowerCase()) && !safeRoles.contains(r.toLowerCase())) {
                            safeRoles.add(r.toLowerCase());
                        }
                    }
                }
                if (safeRoles.isEmpty()) safeRoles.add("user");
                String primaryRole = safeRoles.get(0);

                List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                for (String r : safeRoles) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + r.toUpperCase()));
                }

                AuthUser principal = new AuthUser(uid, username, primaryRole);
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(principal, null, authorities);
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (Exception e) {
                log.debug("JWKS decode failed, falling through to legacy filter: {}", e.getMessage());
            }
        }
        chain.doFilter(request, response);
    }

    private static Long numberClaim(Jwt jwt, String name) {
        Object v = jwt.getClaim(name);
        if (v instanceof Number n) return n.longValue();
        if (v instanceof String s) try { return Long.parseLong(s); } catch (NumberFormatException ignored) {}
        return null;
    }

    private boolean looksLikeRs256(String token) {
        int firstDot = token.indexOf('.');
        if (firstDot < 0) return false;
        String header = token.substring(0, firstDot);
        try {
            String json = new String(Base64.getUrlDecoder().decode(header), StandardCharsets.UTF_8);
            JsonNode node = objectMapper.readTree(json);
            return "RS256".equals(node.path("alg").asText(null));
        } catch (Exception e) {
            return false;
        }
    }

    private static String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) return header.substring(7);
        return null;
    }
}
