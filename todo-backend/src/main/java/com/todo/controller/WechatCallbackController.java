package com.todo.controller;

import com.todo.service.WechatCallbackService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 微信服务器消息回调。
 * 处理服务器配置验证（GET echostr）和消息/事件接收（POST XML）。
 */
@Slf4j
@RestController
@RequestMapping("/wechat")
@RequiredArgsConstructor
public class WechatCallbackController {

    private final WechatCallbackService callbackService;

    /**
     * 服务器配置验证（微信服务器发起的 GET 请求）。
     */
    @GetMapping("/callback")
    public String verify(@RequestParam("signature") String signature,
                         @RequestParam("timestamp") String timestamp,
                         @RequestParam("nonce") String nonce,
                         @RequestParam("echostr") String echostr) {
        if (callbackService.checkSignature(signature, timestamp, nonce)) {
            log.debug("WeChat server verification passed");
            return echostr;
        }
        log.warn("WeChat server verification failed: signature={}, timestamp={}, nonce={}",
                signature, timestamp, nonce);
        return "verification failed";
    }

    /**
     * 消息和事件接收（微信服务器发起的 POST 请求，XML 格式）。
     */
    @PostMapping("/callback")
    public String handleMessage(@RequestBody String xmlBody,
                                @RequestParam("signature") String signature,
                                @RequestParam("timestamp") String timestamp,
                                @RequestParam("nonce") String nonce,
                                HttpServletRequest request) {
        if (!callbackService.checkSignature(signature, timestamp, nonce)) {
            log.warn("WeChat message signature verification failed");
            return "success"; // 微信要求回复 success 避免重试
        }
        if (!callbackService.consumeNonce(nonce)) {
            log.warn("WeChat message replay detected, nonce already consumed: {}", nonce);
            return "success";
        }
        return callbackService.handleMessage(xmlBody);
    }
}
