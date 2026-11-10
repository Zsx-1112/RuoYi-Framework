package com.ruoyi.aiedu.pay;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.aiedu.config.AiPayProperties;
import com.ruoyi.aiedu.pay.wechat.WechatPayChannel;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 支付渠道注册表：按渠道编码路由到具体适配器。
 *
 * <p>MOCK 渠道始终注册（是否可用由 {@code aiedu.pay.mock-enabled} 决定），
 * 其余渠道按 {@code aiedu.pay.channels} 的配置逐一实例化为 {@link HttpPayChannel}。</p>
 *
 * @author ruoyi
 */
@Component
public class AiPayChannelRegistry {

    private static final Logger log = LoggerFactory.getLogger(AiPayChannelRegistry.class);

    private final Map<String, IAiPayChannel> channels;

    public AiPayChannelRegistry(AiPayProperties payProperties, ObjectMapper objectMapper) {
        Map<String, IAiPayChannel> map = new LinkedHashMap<>();
        map.put(MockPayChannel.CHANNEL_CODE, new MockPayChannel(payProperties));
        payProperties.getChannels().forEach((code, config) -> {
            if (!StringUtils.hasText(code) || config == null) {
                return;
            }
            if (MockPayChannel.CHANNEL_CODE.equalsIgnoreCase(code)) {
                // MOCK 由 mock-enabled 单独控制，不能被 channels 配置覆盖
                return;
            }
            if (config.isWechat()) {
                if (!StringUtils.hasText(config.getNotifyUrl())) {
                    config.setNotifyUrl(payProperties.getNotifyUrl());
                }
                map.put(code, new WechatPayChannel(code, config, objectMapper, null));
                return;
            }
            map.put(code, new HttpPayChannel(code, config, payProperties, objectMapper));
        });
        this.channels = Collections.unmodifiableMap(map);
        log.info("支付渠道注册完成: {}", map.keySet());
    }

    /**
     * 按编码取渠道，不存在时抛业务异常。
     *
     * @param channelCode 渠道编码
     * @return 支付渠道
     * @throws ServiceException 渠道不存在
     */
    public IAiPayChannel get(String channelCode) {
        IAiPayChannel channel = channels.get(channelCode);
        if (channel == null) {
            throw new ServiceException("不支持的支付渠道: " + channelCode);
        }
        return channel;
    }

    /**
     * 按编码取可用渠道，不存在或未启用时抛业务异常。
     *
     * @param channelCode 渠道编码
     * @return 支付渠道
     * @throws ServiceException 渠道不可用
     */
    public IAiPayChannel requireEnabled(String channelCode) {
        IAiPayChannel channel = get(channelCode);
        if (!channel.isEnabled()) {
            throw new ServiceException("支付渠道暂不可用: " + channelCode);
        }
        return channel;
    }

    /**
     * 按编码取渠道，不存在或不可用时返回 null（用于关单等尽力而为的场景）。
     *
     * @param channelCode 渠道编码
     * @return 支付渠道或 null
     */
    public IAiPayChannel findEnabled(String channelCode) {
        IAiPayChannel channel = channelCode == null ? null : channels.get(channelCode);
        return channel != null && channel.isEnabled() ? channel : null;
    }

    /**
     * 取第一个可用的微信支付渠道（回调验签用）。
     *
     * @return 微信渠道，未启用时返回 null
     */
    public WechatPayChannel wechatChannel() {
        for (IAiPayChannel channel : channels.values()) {
            if (channel instanceof WechatPayChannel wechat && wechat.isEnabled()) {
                return wechat;
            }
        }
        return null;
    }

    /**
     * 当前可用的渠道列表。
     *
     * @return 可用渠道
     */
    public List<IAiPayChannel> enabledChannels() {
        List<IAiPayChannel> result = new ArrayList<>();
        for (IAiPayChannel channel : channels.values()) {
            if (channel.isEnabled()) {
                result.add(channel);
            }
        }
        return result;
    }

    /**
     * 解析实际使用的渠道：指定渠道优先，其次订单上记录的渠道，最后回退到第一个可用渠道。
     *
     * <p>订单里记录的渠道可能已经下线（例如历史订单默认写的 MOCK，
     * 而生产环境关闭了模拟支付），因此这里只接受「当前可用」的渠道，
     * 不可用时回退，避免用户点支付就直接报错。</p>
     *
     * @param requested    前端指定渠道
     * @param orderChannel 订单记录的渠道
     * @return 渠道编码
     * @throws ServiceException 无可用渠道
     */
    public String resolveChannelCode(String requested, String orderChannel) {
        if (StringUtils.hasText(requested)) {
            if (findEnabled(requested) != null) {
                return requested;
            }
            log.warn("请求的支付渠道不可用，将自动回退 channel={}", requested);
        }
        if (StringUtils.hasText(orderChannel) && findEnabled(orderChannel) != null) {
            return orderChannel;
        }
        List<IAiPayChannel> enabled = enabledChannels();
        if (enabled.isEmpty()) {
            throw new ServiceException("当前没有可用的支付渠道，请联系管理员");
        }
        return enabled.get(0).getChannelCode();
    }
}
