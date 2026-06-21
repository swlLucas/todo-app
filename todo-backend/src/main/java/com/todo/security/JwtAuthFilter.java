package com.todo.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final StringRedisTemplate redis;
    private final UserAccessGuard userAccessGuard;

    public static final String BLACKLIST_PREFIX = "jwt:blacklist:";

    @Value("${app.auth.local-password-enabled:true}")
    private boolean localPasswordEnabled;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        if (!localPasswordEnabled) {
            chain.doFilter(request, response);
            return;
        }
        try {
            String token = extractToken(request);
            if (StringUtils.hasText(token) && jwtUtil.isValid(token)) {
                Boolean blacklisted = redis.hasKey(BLACKLIST_PREFIX + token);
                if (Boolean.TRUE.equals(blacklisted)) {
                    log.debug("Token in blacklist");
                } else if ("access".equals(jwtUtil.getType(token))) {
                    Long userId = jwtUtil.getUserId(token);
                    if (!userAccessGuard.canAccess(userId)) {
                        log.debug("Legacy token rejected for disabled or missing user: {}", userId);
                    } else {
                        String username = jwtUtil.getUsername(token);
                        String role = jwtUtil.getRole(token);
                        String authority = "ROLE_" + (role != null ? role.toUpperCase() : "GUEST");

                        AuthUser principal = new AuthUser(userId, username, role != null ? role : "guest");
                        UsernamePasswordAuthenticationToken auth =
                                new UsernamePasswordAuthenticationToken(
                                        principal, null,
                                        List.of(new SimpleGrantedAuthority(authority)));
                        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Cannot set authentication: {}", e.getMessage());
            SecurityContextHolder.clearContext();
        }
        chain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
