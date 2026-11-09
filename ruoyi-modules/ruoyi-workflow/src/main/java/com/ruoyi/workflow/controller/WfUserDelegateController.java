
package com.ruoyi.workflow.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.workflow.domain.WfUserDelegate;
import com.ruoyi.workflow.service.IWfUserDelegateService;

/**
 * 用户委托代理管理
 *
 * @author ruoyi
 * @since 2026-04-29
 */
@RestController
@RequestMapping("/delegate")
public class WfUserDelegateController extends BaseController {
    @Autowired
    private IWfUserDelegateService wfUserDelegateService;

    @RequiresPermissions("workflow:delegate:list")
    @GetMapping("/list")
    public TableDataInfo list(WfUserDelegate query) {
        startPage();
        Long userId = SecurityUtils.getUserId();
        if (!SecurityUtils.isAdmin(userId)) {
            // 数据级隔离：非管理员只能查看本人作为委托人的配置
            query.setDelegatorId(userId);
        }
        List<WfUserDelegate> list = wfUserDelegateService.selectWfUserDelegateList(query);
        return getDataTable(list);
    }

    @RequiresPermissions("workflow:delegate:query")
    @GetMapping("/{delegateId}")
    public AjaxResult getInfo(@PathVariable Long delegateId) {
        return success(wfUserDelegateService.selectOwnedWfUserDelegate(delegateId, SecurityUtils.getUserId()));
    }

    @RequiresPermissions("workflow:delegate:add")
    @Log(title = "用户委托代理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody WfUserDelegate delegate) {
        return toAjax(wfUserDelegateService.insertWfUserDelegate(delegate, SecurityUtils.getUserId(),
                SecurityUtils.getUsername()));
    }

    @RequiresPermissions("workflow:delegate:edit")
    @Log(title = "用户委托代理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody WfUserDelegate delegate) {
        return toAjax(wfUserDelegateService.updateWfUserDelegate(delegate, SecurityUtils.getUserId(),
                SecurityUtils.getUsername()));
    }

    @RequiresPermissions("workflow:delegate:edit")
    @Log(title = "用户委托代理", businessType = BusinessType.UPDATE)
    @PutMapping("/{delegateId}/enabled/{enabled}")
    public AjaxResult changeEnabled(@PathVariable Long delegateId, @PathVariable String enabled) {
        return toAjax(wfUserDelegateService.updateEnabled(delegateId, enabled, SecurityUtils.getUserId(),
                SecurityUtils.getUsername()));
    }

    @RequiresPermissions("workflow:delegate:remove")
    @Log(title = "用户委托代理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{delegateIds}")
    public AjaxResult remove(@PathVariable Long[] delegateIds) {
        return toAjax(wfUserDelegateService.deleteWfUserDelegateByIds(delegateIds, SecurityUtils.getUserId()));
    }
}

