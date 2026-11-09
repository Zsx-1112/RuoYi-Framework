package com.ruoyi.aiedu.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetAddress;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 支付回调来源 IP 白名单匹配工具。
 *
 * <p>白名单条目支持单 IP（如 127.0.0.1）与 IPv4 网段（如 10.0.0.0/8）两种写法。
 * 容器或网关场景下，客户端地址可能被上报为 IPv4 映射的 IPv6 地址
 * （如 0:0:0:0:0:ffff:a00:1），比较前会先还原为点分十进制，避免网段规则被绕过。</p>
 *
 * @author ruoyi
 */
public final class IpWhitelistUtil {

    private static final Logger log = LoggerFactory.getLogger(IpWhitelistUtil.class);

    /**
     * 仅允许数字与 . :，防止非 IP 字面量触发 DNS 解析
     */
    private static final Pattern IP_LITERAL = Pattern.compile("^[0-9a-fA-F:.]+$");

    private IpWhitelistUtil() {
    }

    /**
     * 判断客户端 IP 是否命中白名单中的任意一条规则。
     *
     * @param clientIp  客户端 IP
     * @param whitelist 白名单条目，支持单 IP 与 IPv4 网段
     * @return 命中任意条目返回 true
     */
    public static boolean matches(String clientIp, List<String> whitelist) {
        if (clientIp == null || clientIp.isBlank() || whitelist == null || whitelist.isEmpty()) {
            return false;
        }
        for (String entry : whitelist) {
            if (entry == null || entry.isBlank()) {
                continue;
            }
            if (matchesEntry(clientIp.trim(), entry.trim())) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesEntry(String clientIp, String entry) {
        if (entry.contains("/")) {
            return matchesCidr(clientIp, entry);
        }
        InetAddress client = parse(clientIp);
        InetAddress allowed = parse(entry);
        return client != null && allowed != null && sameAddress(client, allowed);
    }

    private static boolean matchesCidr(String clientIp, String cidrEntry) {
        String[] parts = cidrEntry.split("/", 2);
        if (parts.length != 2) {
            log.warn("IP白名单条目缺少网段前缀: {}", cidrEntry);
            return false;
        }
        int prefix = parsePrefix(parts[1]);
        InetAddress client = parse(clientIp);
        InetAddress network = parse(parts[0]);
        if (client == null || network == null || prefix < 0) {
            log.warn("IP白名单条目格式错误: {}", cidrEntry);
            return false;
        }
        byte[] clientBytes = unwrap(client.getAddress());
        byte[] networkBytes = unwrap(network.getAddress());
        if (clientBytes.length != networkBytes.length || prefix > clientBytes.length * 8) {
            log.warn("IP白名单网段前缀越界: entry={}, clientIp={}", cidrEntry, clientIp);
            return false;
        }

        int fullBytes = prefix / 8;
        for (int i = 0; i < fullBytes; i++) {
            if (clientBytes[i] != networkBytes[i]) {
                return false;
            }
        }
        int remainder = prefix % 8;
        if (remainder > 0) {
            int mask = 0xFF << (8 - remainder);
            return (clientBytes[fullBytes] & mask) == (networkBytes[fullBytes] & mask);
        }
        return true;
    }

    private static int parsePrefix(String text) {
        try {
            int value = Integer.parseInt(text.trim());
            return value >= 0 ? value : -1;
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private static boolean sameAddress(InetAddress left, InetAddress right) {
        return Arrays.equals(unwrap(left.getAddress()), unwrap(right.getAddress()));
    }

    private static byte[] unwrap(byte[] address) {
        if (address.length != 16) {
            return address;
        }
        for (int i = 0; i < 10; i++) {
            if (address[i] != 0) {
                return address;
            }
        }
        if (address[10] == (byte) 0xFF && address[11] == (byte) 0xFF) {
            byte[] ipv4 = new byte[4];
            System.arraycopy(address, 12, ipv4, 0, 4);
            return ipv4;
        }
        return address;
    }

    private static InetAddress parse(String text) {
        if (text == null || !IP_LITERAL.matcher(text.trim()).matches()) {
            return null;
        }
        try {
            return InetAddress.getByName(text.trim());
        } catch (Exception ex) {
            log.warn("IP白名单条目无法解析: {}", text);
            return null;
        }
    }
}
