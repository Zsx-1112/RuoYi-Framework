package com.ruoyi.aiedu.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.aiedu.domain.AiUserQuotaSnapshot;
import com.ruoyi.aiedu.domain.dto.AiQuotaAdjustDTO;
import com.ruoyi.aiedu.service.IAiAdminQuotaService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;

@RestController
@RequestMapping("/admin/quota")
public class AiAdminQuotaController extends BaseController {

    @Autowired
    private IAiAdminQuotaService aiAdminQuotaService;

    @RequiresPermissions("aiedu:quota:list")
    @GetMapping("/list")
    public TableDataInfo list(AiUserQuotaSnapshot snapshot) {
        startPage();
        List<AiUserQuotaSnapshot> list = aiAdminQuotaService.selectAllSnapshots(snapshot);
        return getDataTable(list);
    }

    @RequiresPermissions("aiedu:quota:edit")
    @Log(title = "用户额度管理", businessType = BusinessType.UPDATE)
    @PostMapping("/adjust")
    public AjaxResult adjust(@RequestBody AiQuotaAdjustDTO dto) {
        return toAjax(aiAdminQuotaService.adjustQuota(dto.getSnapshotId(), dto.getNewTotal(), SecurityUtils.getUsername()));
    }
}
