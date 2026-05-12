package com.todo.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.todo.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 微信服务端 API 调用封装。
 * 负责 code2Session、access_token 管理、模板消息发送。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatApiService {

    private static final String CODE2SESSION_URL =
            "https://api.weixin.qq.com/sns/jscode2session?appid={appid}&secret={secret}&js_code={code}&grant_type=authorization_code";
    private static final String MP_OAUTH_ACCESS_TOKEN_URL =
            "https://api.weixin.qq.com/sns/oauth2/access_token?appid={appid}&secret={secret}&code={code}&grant_type=authorization_code";
    private static final String MP_USERINFO_URL =
            "https://api.weixin.qq.com/sns/userinfo?access_token={accessToken}&openid={openid}&lang=zh_CN";
    private static final String ACCESS_TOKEN_URL =
            "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid={appid}&secret={secret}";
    private static final String TEMPLATE_SEND_URL =
            "https://api.weixin.qq.com/cgi-bin/message/template/send?access_token={accessToken}";

    private static final String ACCESS_TOKEN_REDIS_KEY = "wx:access_token";
    private static final long ACCESS_TOKEN_TTL_SECONDS = 7000; // 微信默认 7200s，留 200s 缓冲

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final RestClient restClient = RestClient.create();

    @Value("${app.wechat.app-id}")
    private String appId;

    @Value("${app.wechat.app-secret}")
    private String appSecret;

    /**
     * 用 wx.login() 返回的临时 code 换取 openid 和 session_key。
     */
    public WechatSession code2Session(String code) {
        JsonNode resp = restClient.get()
                .uri(CODE2SESSION_URL, appId, appSecret, code)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(JsonNode.class);

        if (resp == null) {
            throw new BusinessException("微信服务无响应，请稍后重试");
        }

        // 微信错误响应：errcode != 0
        if (resp.has("errcode") && resp.get("errcode").asInt() != 0) {
            int errcode = resp.get("errcode").asInt();
            String errmsg = resp.has("errmsg") ? resp.get("errmsg").asText() : "unknown";
            log.error("WeChat code2Session failed: errcode={}, errmsg={}", errcode, errmsg);
            throw new BusinessException("微信登录失败(" + errcode + ")，请稍后重试");
        }

        String openid = resp.get("openid").asText();
        String sessionKey = resp.get("session_key").asText();
        String unionid = resp.has("unionid") ? resp.get("unionid").asText() : null;

        log.debug("WeChat code2Session success: openid={}", openid);
        return new WechatSession(openid, sessionKey, unionid);
    }

    /**
     * 获取微信 access_token，优先从 Redis 缓存读取。
     */
    public String getAccessToken() {
        String cached = redis.opsForValue().get(ACCESS_TOKEN_REDIS_KEY);
        if (cached != null) {
            return cached;
        }
        synchronized (this) {
            // 双重检查，避免并发重复请求
            cached = redis.opsForValue().get(ACCESS_TOKEN_REDIS_KEY);
            if (cached != null) {
                return cached;
            }

            JsonNode resp = restClient.get()
                    .uri(ACCESS_TOKEN_URL, appId, appSecret)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(JsonNode.class);

            if (resp == null || (resp.has("errcode") && resp.get("errcode").asInt() != 0)) {
                String errmsg = resp != null && resp.has("errmsg") ? resp.get("errmsg").asText() : "no response";
                log.error("WeChat getAccessToken failed: {}", errmsg);
                throw new BusinessException("获取微信 access_token 失败");
            }

            String token = resp.get("access_token").asText();
            redis.opsForValue().set(ACCESS_TOKEN_REDIS_KEY, token, ACCESS_TOKEN_TTL_SECONDS, TimeUnit.SECONDS);
            log.debug("WeChat access_token refreshed");
            return token;
        }
    }

    /**
     * 发送订阅消息（模板消息）。
     *
     * @param openid     接收者 openid
     * @param templateId 模板 ID
     * @param data       模板数据，key 为模板字段名，value 为 { "value": "..." }
     * @param page       点击消息跳转的小程序页面（可选）
     */
    public void sendTemplateMessage(String openid, String templateId, Map<String, Object> data, String page) {
        String accessToken = getAccessToken();

        Map<String, Object> body = new java.util.LinkedHashMap<>();
        body.put("touser", openid);
        body.put("template_id", templateId);
        body.put("data", data);
        if (page != null && !page.isEmpty()) {
            body.put("page", page);
        }

        try {
            String bodyJson = objectMapper.writeValueAsString(body);
            JsonNode resp = restClient.post()
                    .uri(TEMPLATE_SEND_URL, accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(bodyJson)
                    .retrieve()
                    .body(JsonNode.class);

            if (resp != null && resp.has("errcode") && resp.get("errcode").asInt() != 0) {
                int errcode = resp.get("errcode").asInt();
                String errmsg = resp.has("errmsg") ? resp.get("errmsg").asText() : "unknown";
                log.warn("WeChat sendTemplateMessage failed: errcode={}, errmsg={}", errcode, errmsg);
            } else {
                log.debug("WeChat template message sent: openid={}, templateId={}", openid, templateId);
            }
        } catch (Exception e) {
            log.error("WeChat sendTemplateMessage error: openid={}, templateId={}", openid, templateId, e);
        }
    }

    /**
     * 公众号网页授权：用 code 换取 access_token 和 openid。
     */
    public WechatMpToken mpCode2Token(String code) {
        JsonNode resp = restClient.get()
                .uri(MP_OAUTH_ACCESS_TOKEN_URL, appId, appSecret, code)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(JsonNode.class);

        if (resp == null) {
            throw new BusinessException("微信服务无响应，请稍后重试");
        }

        if (resp.has("errcode") && resp.get("errcode").asInt() != 0) {
            int errcode = resp.get("errcode").asInt();
            String errmsg = resp.has("errmsg") ? resp.get("errmsg").asText() : "unknown";
            log.error("WeChat mpCode2Token failed: errcode={}, errmsg={}", errcode, errmsg);
            throw new BusinessException("微信授权失败(" + errcode + ")，请稍后重试");
        }

        String accessToken = resp.get("access_token").asText();
        String openid = resp.get("openid").asText();
        String scope = resp.has("scope") ? resp.get("scope").asText() : null;
        return new WechatMpToken(accessToken, openid, scope);
    }

    /**
     * 公众号网页授权：获取用户信息（昵称、头像等）。
     * 仅在 scope 为 snsapi_userinfo 时可调用；snsapi_base 时会返回 null。
     */
    public WechatMpUserInfo getMpUserInfo(String oauthAccessToken, String openid) {
        JsonNode resp = restClient.get()
                .uri(MP_USERINFO_URL, oauthAccessToken, openid)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(JsonNode.class);

        if (resp == null || (resp.has("errcode") && resp.get("errcode").asInt() != 0)) {
            String errmsg = resp != null && resp.has("errmsg") ? resp.get("errmsg").asText() : "no response";
            log.warn("WeChat getMpUserInfo failed: {}", errmsg);
            return null;
        }

        String nickname = resp.has("nickname") ? resp.get("nickname").asText() : null;
        String avatarUrl = resp.has("headimgurl") ? resp.get("headimgurl").asText() : null;
        return new WechatMpUserInfo(nickname, avatarUrl);
    }

    /**
     * code2Session 返回结果。
     */
    public record WechatSession(String openid, String sessionKey, String unionid) {}

    /** 公众号 OAuth code2Token 返回。 */
    public record WechatMpToken(String accessToken, String openid, String scope) {}

    /** 公众号用户信息。 */
    public record WechatMpUserInfo(String nickname, String avatarUrl) {}
}
