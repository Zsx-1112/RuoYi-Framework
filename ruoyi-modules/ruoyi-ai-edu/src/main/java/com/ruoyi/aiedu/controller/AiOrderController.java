package com.ruoyi.aiedu.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.aiedu.config.AiPayProperties;
import com.ruoyi.aiedu.domain.dto.AiOrderCreateDTO;
import com.ruoyi.aiedu.domain.vo.AiOrderVO;
import com.ruoyi.aiedu.limiter.AiRateLimiter;
import com.ruoyi.aiedu.service.IAiOrderService;
import com.ruoyi.aiedu.service.IAiPayService;

import jakarta.servlet.http.HttpServletRequest;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.utils.SecurityUtils;

@RestController
@RequestMapping("/order")
public class AiOrderController extends BaseController {
    @Autowired
    private IAiOrderService aiOrderService;

    @Autowired
    private AiRateLimiter aiRateLimiter;

    @Autowired
    private AiPayProperties aiPayProperties;

    @Autowired
    private IAiPayService aiPayService;

    @Value("${spring.profiles.active:prod}")
    private String activeProfile;

    private static final Set<String> PROD_PROFILES = Set.of("prod", "production", "master");

    @Log(title = "订单管理", businessType = BusinessType.INSERT)
    @PostMapping("/create")
    public AjaxResult create(@Validated @RequestBody AiOrderCreateDTO dto) {
        aiRateLimiter.enter("ai:order:create");
        return success(aiOrderService.create(SecurityUtils.getUserId(), SecurityUtils.getUsername(), dto));
    }

    @GetMapping("/detail/{orderNo}")
    public AjaxResult detail(@PathVariable String orderNo) {
        return success(aiOrderService.detail(SecurityUtils.getUserId(), orderNo));
    }

    @GetMapping("/myList")
    public AjaxResult myList() {
        List<AiOrderVO> list = aiOrderService.myList(SecurityUtils.getUserId());
        return success(list);
    }

    /**
     * 可用支付渠道列表。
     *
     * @return 渠道选项
     */
    @GetMapping("/channels")
    public AjaxResult channels() {
        return success(aiPayService.listChannels());
    }

    /**
     * 统一下单：返回前端唤起支付所需参数。
     *
     * @param orderNo     订单号
     * @param channelCode 支付渠道（可空，空则自动选择）
     * @param request     请求对象（用于取客户端 IP）
     * @return 支付参数
     */
    @Log(title = "订单管理", businessType = BusinessType.OTHER)
    @PostMapping("/pay")
    public AjaxResult pay(@RequestParam String orderNo,
                          @RequestParam(required = false) String channelCode,
                          @RequestParam(required = false) String payMode,
                          @RequestParam(required = false) String code,
                          HttpServletRequest request) {
        aiRateLimiter.enter("ai:order:pay");
        return success(aiPayService.unifiedOrder(SecurityUtils.getUserId(), orderNo, channelCode,
                request == null ? null : request.getRemoteAddr(), payMode, code));
    }

    @Log(title = "订单管理", businessType = BusinessType.UPDATE)
    @PostMapping("/cancel/{orderNo}")
    public AjaxResult cancel(@PathVariable String orderNo) {
        return success(aiOrderService.cancel(SecurityUtils.getUserId(), SecurityUtils.getUsername(), orderNo));
    }

    @Log(title = "订单管理", businessType = BusinessType.OTHER)
    @PostMapping("/mockPay")
    public AjaxResult mockPay(@RequestParam String orderNo) {
        if (!aiPayProperties.isMockEnabled()) {
            throw new ServiceException("Mock 支付已关闭，请使用正式支付渠道");
        }
        Set<String> profiles = Arrays.stream(activeProfile.split(","))
                .map(String::trim).collect(Collectors.toSet());
        if (profiles.stream().anyMatch(PROD_PROFILES::contains)) {
            throw new ServiceException("生产环境禁止使用 Mock 支付");
        }
        aiRateLimiter.enter("ai:order:mockPay");
        return success(aiOrderService.mockPay(SecurityUtils.getUserId(), SecurityUtils.getUsername(), orderNo));
    }
}
