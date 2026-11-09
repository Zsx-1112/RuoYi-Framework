
package com.ruoyi.workflow.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.workflow.domain.WfCc;
import com.ruoyi.workflow.service.IWfCcService;

/**
 * 流程抄送管理
 *
 * @author ruoyi
 * @since 2026-04-29
 */
@RestController
@RequestMapping("/cc")
public class WfCcController extends BaseController {
    @Autowired
    private IWfCcService wfCcService;

    @RequiresPermissions("workflow:task:todo")
    @GetMapping("/myList")
    public TableDataInfo myList(WfCc query) {
        query.setUserId(SecurityUtils.getUserId());
        List<WfCc> list = wfCcService.selectMyCcList(query);
        return getDataTable(list);
    }

    @RequiresPermissions("workflow:task:todo")
    @GetMapping("/unreadCount")
    public AjaxResult unreadCount() {
        return success(wfCcService.countUnread(SecurityUtils.getUserId()));
    }

    @RequiresPermissions("workflow:task:todo")
    @PutMapping("/read/{ccId}")
    public AjaxResult read(@PathVariable Long ccId) {
        return toAjax(wfCcService.markRead(ccId, SecurityUtils.getUserId()));
    }

    @RequiresPermissions("workflow:task:todo")
    @PutMapping("/readAll")
    public AjaxResult readAll() {
        return toAjax(wfCcService.markAllRead(SecurityUtils.getUserId()));
    }
}

