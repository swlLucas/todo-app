package com.todo.controller;

import com.todo.dto.ApiResponse;
import com.todo.exception.UnauthorizedException;
import com.todo.security.JwtUtil;
import com.todo.security.SecurityUtils;
import com.todo.security.UserAccessGuard;
import com.todo.service.RateLimitService;
import com.todo.service.SseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@RestController
@RequestMapping("/sse")
@RequiredArgsConstructor
public class SseController {

    private static final String TICKET_PREFIX = "sse:ticket:";

    private final SseService sseService;
    private final JwtUtil jwtUtil;
    private final JwtDecoder jwtDecoder;
    private final StringRedisTemplate redis;
    private final UserAccessGuard userAccessGuard;
    private final RateLimitService rateLimitService;

    @Value("${app.sse.ticket-ttl-seconds:60}")
    private long ticketTtlSeconds;

    @Value("${app.sse.allow-token-query-fallback:false}")
    private boolean allowTokenQueryFallback;

    @GetMapping("/ticket")
    public ApiResponse<TicketResponse> ticket() {
        Long userId = SecurityUtils.currentUserId();
        rateLimitService.checkSseTicket(userId);
        String ticket = UUID.randomUUID().toString().replace("-", "");
        redis.opsForValue().set(TICKET_PREFIX + ticket,
                String.valueOf(userId),
                ticketTtlSeconds, TimeUnit.SECONDS);
        return ApiResponse.success(new TicketResponse(ticket));
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestParam(required = false) String ticket,
                             @RequestParam(required = false) String token) {
        Long userId = resolveTicket(ticket);
        if (userId == null && allowTokenQueryFallback && token != null && !token.isBlank()) {
            userId = resolveToken(token);
        }
        if (userId == null) {
            throw new UnauthorizedException("Invalid or expired SSE ticket");
        }
        return sseService.subscribe(userId);
    }

    private Long resolveTicket(String ticket) {
        if (ticket == null || ticket.isBlank()) return null;
        String key = TICKET_PREFIX + ticket;
        String userId = redis.opsForValue().get(key);
        redis.delete(key);
        if (userId == null) return null;
        try {
            Long resolvedUserId = Long.parseLong(userId);
            return userAccessGuard.canAccess(resolvedUserId) ? resolvedUserId : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Long resolveToken(String token) {
        try {
            Jwt jwt = jwtDecoder.decode(token);
            if (!"access".equals(jwt.getClaimAsString("typ"))) return null;
            Object uid = jwt.getClaim("uid");
            if (uid instanceof Number n) return canAccess(n.longValue());
            if (uid instanceof String s) return canAccess(Long.parseLong(s));
        } catch (JwtException | NumberFormatException ignored) {}

        if (jwtUtil.isValid(token) && "access".equals(jwtUtil.getType(token))) {
            return canAccess(jwtUtil.getUserId(token));
        }
        return null;
    }

    private Long canAccess(Long userId) {
        return userAccessGuard.canAccess(userId) ? userId : null;
    }

    public record TicketResponse(String ticket) {}
}
