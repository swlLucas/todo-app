package com.todo.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Arrays;
import java.util.Formatter;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class WechatCallbackService {

    // 回调时间戳允许的最大偏移（秒），超出视为重放
    private static final long MAX_TIMESTAMP_SKEW_SECONDS = 300;
    private static final String NONCE_PREFIX = "wx:callback:nonce:";

    private final StringRedisTemplate redis;

    @Value("${app.wechat.mp-token:}")
    private String mpToken;

    private static final String TEXT_REPLY_TEMPLATE =
            "<xml>" +
            "<ToUserName><![CDATA[%s]]></ToUserName>" +
            "<FromUserName><![CDATA[%s]]></FromUserName>" +
            "<CreateTime>%d</CreateTime>" +
            "<MsgType><![CDATA[text]]></MsgType>" +
            "<Content><![CDATA[%s]]></Content>" +
            "</xml>";

    private static final String EVENT_SUBSCRIBE = "subscribe";
    private static final String EVENT_UNSUBSCRIBE = "unsubscribe";
    private static final String EVENT_CLICK = "CLICK";
    private static final String EVENT_VIEW = "VIEW";

    private static final String WELCOME_MSG =
            "Welcome to Todo Assistant.\n\n" +
            "Send task, stats, help, bind, or login to get guidance.";

    public boolean checkSignature(String signature, String timestamp, String nonce) {
        if (mpToken == null || mpToken.isEmpty()) {
            log.error("app.wechat.mp-token is not configured");
            return false;
        }
        if (!isFreshTimestamp(timestamp)) {
            log.warn("WeChat callback timestamp out of window: {}", timestamp);
            return false;
        }
        String[] arr = {mpToken, timestamp, nonce};
        Arrays.sort(arr);
        String raw = arr[0] + arr[1] + arr[2];
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] digest = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            Formatter formatter = new Formatter();
            for (byte b : digest) {
                formatter.format("%02x", b);
            }
            String computed = formatter.toString();
            formatter.close();
            return computed.equals(signature);
        } catch (Exception e) {
            log.error("SHA-1 signature check failed", e);
            return false;
        }
    }

    private boolean isFreshTimestamp(String timestamp) {
        if (timestamp == null || timestamp.isBlank()) return false;
        try {
            long ts = Long.parseLong(timestamp.trim());
            long now = Instant.now().getEpochSecond();
            return Math.abs(now - ts) <= MAX_TIMESTAMP_SKEW_SECONDS;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // 消费 nonce：首次返回 true，重复（重放）返回 false
    public boolean consumeNonce(String nonce) {
        if (nonce == null || nonce.isBlank()) return false;
        Boolean firstSeen = redis.opsForValue()
                .setIfAbsent(NONCE_PREFIX + nonce, "1", MAX_TIMESTAMP_SKEW_SECONDS, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(firstSeen);
    }

    public String handleMessage(String xmlBody) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);

            Document doc = factory.newDocumentBuilder()
                    .parse(new ByteArrayInputStream(xmlBody.getBytes(StandardCharsets.UTF_8)));

            Element root = doc.getDocumentElement();
            String toUserName = textContent(root, "ToUserName");
            String fromUserName = textContent(root, "FromUserName");
            String msgType = textContent(root, "MsgType");

            log.debug("WeChat message: from={}, type={}", fromUserName, msgType);

            if ("text".equals(msgType)) {
                return handleText(fromUserName, toUserName, textContent(root, "Content"));
            } else if ("event".equals(msgType)) {
                return handleEvent(fromUserName, toUserName,
                        textContent(root, "Event"), textContent(root, "EventKey"));
            }
        } catch (Exception e) {
            log.error("Failed to parse WeChat message", e);
        }
        return "success";
    }

    private String handleText(String fromUser, String toUser, String content) {
        String trimmed = content != null ? content.trim().toLowerCase() : "";
        String reply;
        if (trimmed.contains("task") || trimmed.contains("todo") || trimmed.contains("任务") || trimmed.contains("待办")) {
            reply = "Open the Todo menu to view and manage tasks.";
        } else if (trimmed.contains("stats") || trimmed.contains("统计") || trimmed.contains("数据")) {
            reply = "Open the stats menu to view completion data.";
        } else if (trimmed.contains("bind") || trimmed.contains("login") || trimmed.contains("绑定") || trimmed.contains("登录")) {
            reply = "Open the profile page to finish login and binding.";
        } else {
            reply = WELCOME_MSG;
        }
        return buildTextReply(fromUser, toUser, reply);
    }

    private String handleEvent(String fromUser, String toUser, String event, String eventKey) {
        switch (event) {
            case EVENT_SUBSCRIBE:
                log.info("User subscribed: {}", fromUser);
                return buildTextReply(fromUser, toUser, WELCOME_MSG);
            case EVENT_UNSUBSCRIBE:
                log.info("User unsubscribed: {}", fromUser);
                return "success";
            case EVENT_CLICK:
                log.info("Menu click: user={}, key={}", fromUser, eventKey);
                if ("HELP".equals(eventKey)) {
                    return buildTextReply(fromUser, toUser, WELCOME_MSG);
                }
                return "success";
            case EVENT_VIEW:
                log.debug("Menu view: user={}, url={}", fromUser, eventKey);
                return "success";
            default:
                log.debug("Unknown event: {}", event);
                return "success";
        }
    }

    private String textContent(Element parent, String tagName) {
        NodeList list = parent.getElementsByTagName(tagName);
        if (list.getLength() > 0) {
            return list.item(0).getTextContent();
        }
        return null;
    }

    private String buildTextReply(String fromUser, String toUser, String content) {
        return String.format(TEXT_REPLY_TEMPLATE,
                fromUser, toUser, Instant.now().getEpochSecond(), content);
    }
}
