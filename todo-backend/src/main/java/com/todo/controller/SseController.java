package com.todo.controller;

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
        if (!jwtUtil.isValid(token) || !"access".equals(jwtUtil.getType(token))) {
            SseEmitter emitter = new SseEmitter();
            emitter.completeWithError(new IllegalArgumentException("Invalid token"));
            return emitter;
        }
        Long userId = jwtUtil.getUserId(token);
        return sseService.subscribe(userId);
    }
}
