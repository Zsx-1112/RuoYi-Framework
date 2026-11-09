package com.ruoyi.aiedu.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 支付回调来源 IP 白名单匹配测试。
 *
 * <p>白名单条目允许写成单 IP 或 IPv4 网段，本测试覆盖网段边界、IPv4 映射 IPv6 地址，
 * 以及配置错误时的拒绝行为（错误配置必须拒绝，而不是放行）。</p>
 */
class IpWhitelistUtilTest {

    private static final List<String> DEFAULT_WHITELIST =
            Arrays.asList("127.0.0.1", "10.0.0.0/8", "192.168.1.0/24");

    @Test
    void matchesSingleIp() {
        assertThat(IpWhitelistUtil.matches("127.0.0.1", DEFAULT_WHITELIST)).isTrue();
        assertThat(IpWhitelistUtil.matches("8.8.8.8", DEFAULT_WHITELIST)).isFalse();
    }

    @Test
    void matchesCidrPrefix8() {
        assertThat(IpWhitelistUtil.matches("10.123.45.67", DEFAULT_WHITELIST)).isTrue();
        assertThat(IpWhitelistUtil.matches("11.0.0.1", DEFAULT_WHITELIST)).isFalse();
    }

    @Test
    void matchesCidrPrefix24OnlyWithinSameNetwork() {
        assertThat(IpWhitelistUtil.matches("192.168.1.9", DEFAULT_WHITELIST)).isTrue();
        assertThat(IpWhitelistUtil.matches("192.168.2.9", DEFAULT_WHITELIST)).isFalse();
    }

    @Test
    void matchesCidrPrefix30Boundary() {
        List<String> whitelist = Collections.singletonList("10.0.0.0/30");

        assertThat(IpWhitelistUtil.matches("10.0.0.0", whitelist)).isTrue();
        assertThat(IpWhitelistUtil.matches("10.0.0.1", whitelist)).isTrue();
        assertThat(IpWhitelistUtil.matches("10.0.0.2", whitelist)).isTrue();
        assertThat(IpWhitelistUtil.matches("10.0.0.3", whitelist)).isTrue();
        assertThat(IpWhitelistUtil.matches("10.0.0.4", whitelist)).isFalse();
    }

    @Test
    void matchesIpv4MappedIpv6ClientAddress() {
        List<String> whitelist = Collections.singletonList("10.0.0.0/8");

        assertThat(IpWhitelistUtil.matches("0:0:0:0:0:ffff:a00:1", whitelist)).isTrue();
        assertThat(IpWhitelistUtil.matches("0:0:0:0:0:ffff:b00:1", whitelist)).isFalse();
        assertThat(IpWhitelistUtil.matches("0:0:0:0:0:ffff:7f00:1",
                Collections.singletonList("127.0.0.1"))).isTrue();
    }

    @Test
    void matchesSingleIpWhenClientIsIpv4MappedIpv6() {
        assertThat(IpWhitelistUtil.matches("0:0:0:0:0:ffff:a00:1",
                Collections.singletonList("10.0.0.1"))).isTrue();
    }

    @Test
    void ignoresMalformedEntriesInsteadOfThrowing() {
        List<String> whitelist = Arrays.asList("not-an-ip", "10.0.0.0/xx", "1.2.3.4", null, "");

        assertThat(IpWhitelistUtil.matches("1.2.3.4", whitelist)).isTrue();
        assertThat(IpWhitelistUtil.matches("9.9.9.9", whitelist)).isFalse();
    }

    @Test
    void nonIpLiteralNeverMatches() {
        List<String> whitelist = Arrays.asList("10.0.0.0/8", "attacker.example", "localhost");

        assertThat(IpWhitelistUtil.matches("attacker.example", whitelist)).isFalse();
        assertThat(IpWhitelistUtil.matches("localhost", whitelist)).isFalse();
    }

    @Test
    void rejectsOutOfRangePrefix() {
        List<String> whitelist = Arrays.asList("10.0.0.0/33", "10.0.0.0/-1", "10.0.0.0");

        assertThat(IpWhitelistUtil.matches("10.0.0.1", whitelist)).isFalse();
    }

    @Test
    void emptyInputIsRejected() {
        assertThat(IpWhitelistUtil.matches(null, DEFAULT_WHITELIST)).isFalse();
        assertThat(IpWhitelistUtil.matches("", DEFAULT_WHITELIST)).isFalse();
        assertThat(IpWhitelistUtil.matches("   ", DEFAULT_WHITELIST)).isFalse();
        assertThat(IpWhitelistUtil.matches("10.0.0.1", null)).isFalse();
        assertThat(IpWhitelistUtil.matches("10.0.0.1", Collections.emptyList())).isFalse();
    }
}
