package com.ruoyi.aiedu.pay.wechat;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.aiedu.config.AiPayProperties;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 小程序 openid 获取与缓存。
 *
 * <p>JSAPI 下单必须带付款人的 openid。小程序侧把 {@code wx.login()} 得到的 code 传上来，
 * 这里调用 {@code jscode2session} 换取 openid，并按用户缓存，避免每次支付都重新换取。</p>
 *
 * @author ruoyi
 */
@Service
public class WechatOpenIdService {

    private static final Logger log = LoggerFactory.getLogger(WechatOpenIdService.class);
    private static final String CACHE_KEY = "aiedu:wx:openid:";
    private static final String SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";
    private static final long CACHE_DAYS = 7L;
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private final AiPayProperties payProperties;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    public WechatOpenIdService(AiPayProperties payProperties, StringRedisTemplate redis,
                               ObjectMapper objectMapper) {
        this.payProperties = payProperties;
        this.redis = redis;
        this.objectMapper = objectMapper;
    }

    /**
     * 取缓存的 openid。
     *
     * @param channelCode 渠道编码
     * @param userId      用户 ID
     * @return openid，未缓存返回 null
     */
    public String cached(String channelCode, Long userId) {
        if (userId == null) {
            return null;
        }
        return redis.opsForValue().get(key(channelCode, userId));
    }

    /**
     * 用 wx.login 的 code 换取 openid，并缓存。
     *
     * @param channelCode 渠道编码
     * @param userId      用户 ID
     * @param jsCode      小程序 wx.login 返回的 code
     * @return openid
     */
    public String exchange(String channelCode, Long userId, String jsCode) {
        if (!StringUtils.hasText(jsCode)) {
            throw new ServiceException("缺少小程序登录凭证 code");
        }
        AiPayProperties.Channel config = payProperties.getChannels().get(channelCode);
        if (config == null || !config.isWechat()) {
            throw new ServiceException("支付渠道不是微信支付: " + channelCode);
        }
        if (!StringUtils.hasText(config.getAppSecret())) {
            throw new ServiceException("微信小程序 AppSecret 未配置，无法换取 openid");
        }
        String url = SESSION_URL
                + "?appid=" + encode(config.getAppId())
                + "&secret=" + encode(config.getAppSecret())
                + "&js_code=" + encode(jsCode)
                + "&grant_type=authorization_code";
        String body;
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();
            HttpResponse<String> response = HTTP_CLIENT.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            body = response.body();
        } catch (IOException ex) {
            throw new ServiceException("换取微信 openid 失败: " + ex.getMessage());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ServiceException("换取微信 openid 被中断");
        }
        JsonNode node;
        try {
            node = objectMapper.readTree(body);
        } catch (IOException ex) {
            throw new ServiceException("微信接口返回无法解析");
        }
        int errcode = node.path("errcode").asInt(0);
        if (errcode != 0) {
            log.warn("jscode2session 失败 errcode={} errmsg={}", errcode, node.path("errmsg").asText(""));
            throw new ServiceException("微信登录失败: " + node.path("errmsg").asText("code 无效或已过期"));
        }
        String openId = node.path("openid").asText("");
        if (!StringUtils.hasText(openId)) {
            throw new ServiceException("微信接口未返回 openid");
        }
        redis.opsForValue().set(key(channelCode, userId), openId, CACHE_DAYS, TimeUnit.DAYS);
        return openId;
    }

    private String key(String channelCode, Long userId) {
        return CACHE_KEY + channelCode + ":" + userId;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }
}
