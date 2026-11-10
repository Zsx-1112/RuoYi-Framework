package com.ruoyi.aiedu.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;

/**
 * 支付签名工具测试。
 *
 * <p>回调验签与渠道下单共用同一套签名规则，任何一处改动都会让真实渠道对不上账，
 * 因此这里对「排序、拼接、HMAC」三个环节分别做守门。</p>
 */
class AiPaySignUtilsTest {

    private static final String SECRET = "test-secret";

    @Test
    void canonicalStringSortsKeysAndAppendsSecret() {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("orderNo", "AIE1");
        params.put("channelCode", "wx");
        params.put("payAmount", "30.00");

        String canonical = AiPaySignUtils.canonicalString(params, SECRET);

        assertThat(canonical).isEqualTo("channelCode=wx&orderNo=AIE1&payAmount=30.00&key=test-secret");
    }

    @Test
    void canonicalStringSkipsNullValuesButKeepsEmptyOnes() {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("orderNo", "AIE1");
        params.put("tradeNo", null);
        params.put("payStatus", "");

        String canonical = AiPaySignUtils.canonicalString(params, SECRET);

        assertThat(canonical).isEqualTo("orderNo=AIE1&payStatus=&key=test-secret");
    }

    @Test
    void signMatchesIndependentHmacComputation() throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("orderNo", "AIE1");
        params.put("channelCode", "wx");

        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String expected = HexFormat.of().formatHex(
                mac.doFinal(("channelCode=wx&orderNo=AIE1&key=" + SECRET).getBytes(StandardCharsets.UTF_8)));

        assertThat(AiPaySignUtils.sign(params, SECRET)).isEqualTo(expected);
    }

    @Test
    void verifyAcceptsMatchingSignIgnoringCase() {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("orderNo", "AIE1");
        String sign = AiPaySignUtils.sign(params, SECRET);

        assertThat(AiPaySignUtils.verify(params, SECRET, sign.toUpperCase())).isTrue();
        assertThat(AiPaySignUtils.verify(params, SECRET, " " + sign + " ")).isTrue();
    }

    @Test
    void verifyRejectsTamperedPayloadWrongSecretAndBlankSign() {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("orderNo", "AIE1");
        String sign = AiPaySignUtils.sign(params, SECRET);

        Map<String, String> tampered = new LinkedHashMap<>(params);
        tampered.put("orderNo", "AIE2");

        assertThat(AiPaySignUtils.verify(tampered, SECRET, sign)).isFalse();
        assertThat(AiPaySignUtils.verify(params, "other-secret", sign)).isFalse();
        assertThat(AiPaySignUtils.verify(params, SECRET, "")).isFalse();
        assertThat(AiPaySignUtils.verify(params, "", sign)).isFalse();
    }
}
