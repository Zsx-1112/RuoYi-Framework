package com.ruoyi.aiedu.service;

import java.util.List;

import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.vo.AiPayOrderVO;
import com.ruoyi.aiedu.pay.PayChannelOption;

/**
 * 统一支付服务：渠道路由、下单参数、渠道关单。
 *
 * @author ruoyi
 */
public interface IAiPayService {

    /**
     * 统一下单，返回前端唤起支付所需参数。
     *
     * @param userId      用户ID
     * @param orderNo     订单号
     * @param channelCode 指定渠道（可空，空则自动选择）
     * @param clientIp    客户端 IP
     * @return 支付参数
     */
    AiPayOrderVO unifiedOrder(Long userId, String orderNo, String channelCode, String clientIp);

    /**
     * 统一下单（带支付方式与小程序登录凭证）。
     *
     * @param userId      用户ID
     * @param orderNo     订单号
     * @param channelCode 指定渠道（可空）
     * @param clientIp    客户端 IP
     * @param payMode     期望支付方式：JSAPI（小程序）/ NATIVE（扫码），可空
     * @param wxCode      小程序 wx.login 返回的 code，仅 JSAPI 首次支付需要
     * @return 支付参数
     */
    AiPayOrderVO unifiedOrder(Long userId, String orderNo, String channelCode, String clientIp,
                              String payMode, String wxCode);

    /**
     * 主动查单兜底：把渠道已支付但本地仍是待支付的订单补成已支付。
     *
     * @return 本次补单数量
     */
    int syncPendingPayments();

    /**
     * 查询当前可用的支付渠道。
     *
     * @return 渠道选项列表
     */
    List<PayChannelOption> listChannels();

    /**
     * 关闭渠道侧未支付订单（尽力而为，失败只记日志）。
     *
     * @param order 本地订单
     */
    void closeChannelOrder(AiOrder order);
}
