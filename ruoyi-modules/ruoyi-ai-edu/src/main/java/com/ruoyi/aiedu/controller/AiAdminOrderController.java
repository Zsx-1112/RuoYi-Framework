package com.ruoyi.aiedu.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiPaymentRecord;
import com.ruoyi.aiedu.domain.AiRefundRecord;
import com.ruoyi.aiedu.service.IAiAdminOrderService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;

@RestController
@RequestMapping("/admin/order")
public class AiAdminOrderController extends BaseController {

    @Autowired
    private IAiAdminOrderService aiAdminOrderService;

    @RequiresPermissions("aiedu:order:list")
    @GetMapping("/list")
    public TableDataInfo list(AiOrder order) {
        startPage();
        List<AiOrder> list = aiAdminOrderService.selectAllOrders(order);
        return getDataTable(list);
    }

    @RequiresPermissions("aiedu:order:query")
    @GetMapping("/{orderNo}")
    public AjaxResult getInfo(@PathVariable String orderNo) {
        AiOrder order = aiAdminOrderService.selectByOrderNo(orderNo);
        if (order == null) {
            return error("订单不存在");
        }
        List<AiPaymentRecord> payments = aiAdminOrderService.selectPaymentsByOrderId(order.getOrderId());
        AjaxResult result = success(order);
        result.put("payments", payments);
        AiRefundRecord refund = aiAdminOrderService.selectRefundByOrderNo(orderNo);
        result.put("refund", refund);
        return result;
    }

    @RequiresPermissions("aiedu:order:refund")
    @Log(title = "订单管理", businessType = BusinessType.UPDATE)
    @PostMapping("/refund/{orderNo}")
    public AjaxResult refund(@PathVariable String orderNo) {
        return success(aiAdminOrderService.refundOrder(orderNo, SecurityUtils.getUsername()));
    }
}
