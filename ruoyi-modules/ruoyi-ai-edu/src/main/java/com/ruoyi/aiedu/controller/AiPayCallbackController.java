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
     * 仅当 server.forward-headers-strategy=native 时才信任 X-Forwarded-For，
     * 防止客户端伪造头绕过白名单。
     */
    private String resolveClientIp(HttpServletRequest request) {
        if ("native".equals(forwardHeadersStrategy)) {
            String ip = request.getHeader("X-Forwarded-For");
            if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
                return ip.split(",")[0].trim();
            }
        }
        String ip = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        return request.getRemoteAddr();
    }
}
