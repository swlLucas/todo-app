package com.todo.controller;

import com.todo.exception.UnauthorizedException;
import com.todo.security.JwtUtil;
import com.todo.service.SseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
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

    /**
     * 建立 SSE 连接。
     * EventSource 不支持自定义 Header，因此 token 通过 query param 传递。
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestParam String token) {
        // 无效 / 过期 / 非 access token：返回 401，让前端 EventSource 走 error 重连
        // 之前抛 IllegalArgumentException 会被 Tomcat 当作 5xx 打全栈错误日志
        if (!jwtUtil.isValid(token) || !"access".equals(jwtUtil.getType(token))) {
            throw new UnauthorizedException("Invalid or expired token");
        }
        Long userId = jwtUtil.getUserId(token);
        return sseService.subscribe(userId);
    }
}
