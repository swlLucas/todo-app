package com.todo.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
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

/**
 * 微信服务器回调处理：签名验证 + 消息/事件处理。
 */
@Slf4j
@Service
public class WechatCallbackService {

    @Value("${app.wechat.mp-token:}")
    private String mpToken;

    // ──── 消息回复模板 ────

    private static final String TEXT_REPLY_TEMPLATE =
            "<xml>" +
            "<ToUserName><![CDATA[%s]]></ToUserName>" +
            "<FromUserName><![CDATA[%s]]></FromUserName>" +
            "<CreateTime>%d</CreateTime>" +
            "<MsgType><![CDATA[text]]></MsgType>" +
            "<Content><![CDATA[%s]]></Content>" +
            "</xml>";

    // ──── 事件类型 ────

    private static final String EVENT_SUBSCRIBE   = "subscribe";
    private static final String EVENT_UNSUBSCRIBE = "unsubscribe";
    private static final String EVENT_CLICK       = "CLICK";
    private static final String EVENT_VIEW        = "VIEW";

    private static final String WELCOME_MSG =
            "欢迎使用 Todo 助手！\n\n" +
            "点击菜单或发送以下关键词：\n" +
            "【今日任务】查看今日待办\n" +
            "【统计】查看完成数据\n" +
            "【帮助】查看使用说明";

    /**
     * SHA1 签名验证。
     */
    public boolean checkSignature(String signature, String timestamp, String nonce) {
        if (mpToken == null || mpToken.isEmpty()) {
            log.warn("app.wechat.mp-token is not configured, skipping signature verification");
            return true; // 未配置时跳过验证，方便开发调试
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

    /**
     * 处理入站 XML 消息，返回 XML 回复（或 "success" 表示不回复）。
     */
    public String handleMessage(String xmlBody) {
        try {
            Document doc = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .parse(new ByteArrayInputStream(xmlBody.getBytes(StandardCharsets.UTF_8)));

            Element root = doc.getDocumentElement();
            String toUserName   = textContent(root, "ToUserName");
            String fromUserName = textContent(root, "FromUserName");
            String msgType      = textContent(root, "MsgType");

            log.debug("WeChat message: from={}, type={}", fromUserName, msgType);

            if ("text".equals(msgType)) {
                String content = textContent(root, "Content");
                return handleText(fromUserName, toUserName, content);
            } else if ("event".equals(msgType)) {
                String event = textContent(root, "Event");
                String eventKey = textContent(root, "EventKey");
                return handleEvent(fromUserName, toUserName, event, eventKey);
            }

        } catch (Exception e) {
            log.error("Failed to parse WeChat message", e);
        }
        return "success"; // 不做回复
    }

    private String handleText(String fromUser, String toUser, String content) {
        String reply;
        String trimmed = content != null ? content.trim() : "";

        if (trimmed.contains("任务") || trimmed.contains("待办") || trimmed.contains("todo")) {
            reply = "请通过公众号菜单进入「我的任务」查看和管理待办事项。";
        } else if (trimmed.contains("统计") || trimmed.contains("数据")) {
            reply = "请通过公众号菜单进入「今日统计」查看完成数据。";
        } else if (trimmed.contains("帮助") || trimmed.contains("help")) {
            reply = WELCOME_MSG;
        } else if (trimmed.contains("绑定") || trimmed.contains("登录")) {
            reply = "请通过公众号菜单进入「个人中心」完成登录绑定。";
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
                // 其他菜单点击由前端 H5 处理（VIEW 类型）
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
