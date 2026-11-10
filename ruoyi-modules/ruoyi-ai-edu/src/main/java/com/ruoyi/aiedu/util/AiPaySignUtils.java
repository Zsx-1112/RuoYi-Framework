package com.ruoyi.aiedu.util;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * 支付渠道签名工具。
 *
 * <p>约定：参与签名的参数按 key 字典序拼接为 {@code k1=v1&k2=v2&...}，
 * 末尾追加 {@code key=<渠道密钥>}，再对整串做 HMAC-SHA256 取小写十六进制。
 * null 值参数不参与签名，空串按 {@code k=&} 参与（与历史回调验签规则保持一致）。</p>
 *
 * <p>出站下单/退款请求与入站回调验签使用同一套规则，渠道方只需实现一次。</p>
 *
 * @author ruoyi
 */
public final class AiPaySignUtils {

    private static final String HMAC_SHA256_ALGORITHM = "HmacSHA256";

    private AiPaySignUtils() {
    }

    /**
     * 按字典序拼接参数并计算签名。
     *
     * @param params 参与签名的参数
     * @param secret 渠道密钥
     * @return 小写十六进制签名
     */
    public static String sign(Map<String, String> params, String secret) {
        return hmacSha256Hex(canonicalString(params, secret), secret);
    }

    /**
     * 验签。
     *
     * @param params 参与签名的参数
     * @param secret 渠道密钥
     * @param sign   渠道给出的签名
     * @return true 为签名一致
     */
    public static boolean verify(Map<String, String> params, String secret, String sign) {
        if (secret == null || secret.isEmpty() || sign == null || sign.isEmpty()) {
            return false;
        }
        return sign(params, secret).equalsIgnoreCase(sign.trim());
    }

    /**
     * 构建待签名原文（仅排序与拼接，不计算哈希），便于排查渠道对接问题。
     *
     * @param params 参与签名的参数
     * @param secret 渠道密钥
     * @return 待签名原文
     */
    public static String canonicalString(Map<String, String> params, String secret) {
        Map<String, String> sorted = new TreeMap<>();
        if (params != null) {
            params.forEach((k, v) -> {
                if (k != null && !k.isEmpty() && v != null) {
                    sorted.put(k, v);
                }
            });
        }
        StringBuilder src = new StringBuilder();
        sorted.forEach((k, v) -> src.append(k).append('=').append(v).append('&'));
        src.append("key=").append(secret == null ? "" : secret);
        return src.toString();
    }

    /**
     * HMAC-SHA256 十六进制签名。
     *
     * @param data 原文
     * @param key  密钥
     * @return 小写十六进制
     */
    public static String hmacSha256Hex(String data, String key) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256_ALGORITHM);
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), HMAC_SHA256_ALGORITHM);
            mac.init(secretKey);
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("HMAC-SHA256 不可用", ex);
        }
    }
}
