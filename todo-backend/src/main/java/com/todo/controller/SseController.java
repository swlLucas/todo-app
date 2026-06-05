package com.todo.controller;

import com.todo.exception.UnauthorizedException;
import com.todo.security.JwtUtil;
import com.todo.service.SseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Slf4j
@RestController
@RequestMapping("/sse")
@RequiredArgsConstructor
public class SseController {

    private final SseService sseService;
    private final JwtUtil jwtUtil;
    private final JwtDecoder jwtDecoder;

    /**
     * 建立 SSE 连接。EventSource 不支持自定义 Header，token 通过 query param 传递。
     * 优先用 RS256 JwtDecoder 验证（auth-server 签发），降级用 HS256 JwtUtil（微信兼容）。
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestParam String token) {
        Long userId = resolveUserId(token);
        if (userId == null) {
            throw new UnauthorizedException("Invalid or expired token");
        }
        return sseService.subscribe(userId);
    }

    private Long resolveUserId(String token) {
        // 1. 尝试 RS256（auth-server）
        try {
            Jwt jwt = jwtDecoder.decode(token);
            if (!"access".equals(jwt.getClaimAsString("typ"))) return null;
            Object uid = jwt.getClaim("uid");
            if (uid instanceof Number n) return n.longValue();
            if (uid instanceof String s) return Long.parseLong(s);
        } catch (JwtException | NumberFormatException ignored) {}

        // 2. 降级到 HS256（微信登录兼容）
        if (jwtUtil.isValid(token) && "access".equals(jwtUtil.getType(token))) {
            return jwtUtil.getUserId(token);
        }
        return null;
    }
}
