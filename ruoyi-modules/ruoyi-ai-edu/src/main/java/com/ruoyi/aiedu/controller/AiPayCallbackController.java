package com.ruoyi.aiedu.controller;

import com.ruoyi.aiedu.config.AiPayProperties;
import com.ruoyi.aiedu.domain.dto.AiPayCallbackDTO;
import com.ruoyi.aiedu.limiter.AiRateLimiter;
import com.ruoyi.aiedu.service.IAiPayCallbackService;
import com.ruoyi.aiedu.util.IpWhitelistUtil;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pay/callback")
public class AiPayCallbackController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(AiPayCallbackController.class);

    @Autowired
    private IAiPayCallbackService payCallbackService;

    @Autowired
    private AiRateLimiter aiRateLimiter;

    @Autowired
    private AiPayProperties aiPayProperties;

    @Value("${server.forward-headers-strategy:none}")
    private String forwardHeadersStrategy;

    @PostMapping
    public AjaxResult callback(@Valid @RequestBody AiPayCallbackDTO dto, HttpServletRequest request) {
        checkIpWhitelist(request);
        aiRateLimiter.enter("ai:pay:callback");
        return success(payCallbackService.handle(dto));
    }

    private void checkIpWhitelist(HttpServletRequest request) {
        var whitelist = aiPayProperties.getCallbackIpWhitelist();
        if (whitelist == null || whitelist.isEmpty()) {
            log.error("IP白名单未配置，拒绝所有支付回调请求。请在配置中设置 aiedu.pay.callback-ip-whitelist");
            throw new ServiceException("支付回调未授权：IP白名单未配置");
        }
        String ip = resolveClientIp(request);
        if (!IpWhitelistUtil.matches(ip, whitelist)) {
            log.warn("支付回调来源IP不在白名单中: ip={}, whitelist={}", ip, whitelist);
            throw new ServiceException("回调来源不在白名单中");
        }
    }

    /**
     * 解析客户端真实IP。
     *
     * <p>仅当 {@code server.forward-headers-strategy=native} 时才信任
     * {@code X-Forwarded-For} / {@code X-Real-IP}：这两个头任何客户端都能伪造，
     * 无条件采信等于把 IP 白名单交给攻击者决定。未开启时只用 TCP 层的 remoteAddr。</p>
     */
    private String resolveClientIp(HttpServletRequest request) {
        if ("native".equals(forwardHeadersStrategy)) {
            String forwarded = request.getHeader("X-Forwarded-For");
            if (StringUtils.hasText(forwarded) && !"unknown".equalsIgnoreCase(forwarded)) {
                return forwarded.split(",")[0].trim();
            }
            String realIp = request.getHeader("X-Real-IP");
            if (StringUtils.hasText(realIp) && !"unknown".equalsIgnoreCase(realIp)) {
                return realIp.trim();
            }
        }
        return request.getRemoteAddr();
    }
}
