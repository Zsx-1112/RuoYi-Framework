package com.ruoyi.aiedu.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.aiedu.domain.AiLessonPackage;
import com.ruoyi.aiedu.service.IAiLessonPackageService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;

/**
 * 课时包管理（后台）。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/admin/lesson/package")
public class AiAdminLessonPackageController extends BaseController {

    @Autowired
    private IAiLessonPackageService lessonPackageService;

    @RequiresPermissions("aiedu:lesson-package:list")
    @GetMapping("/list")
    public TableDataInfo list(AiLessonPackage query) {
        startPage();
        List<AiLessonPackage> list = lessonPackageService.listAll(query);
        return getDataTable(list);
    }

    @RequiresPermissions("aiedu:lesson-package:query")
    @GetMapping("/{packageId}")
    public AjaxResult getInfo(@PathVariable Long packageId) {
        return success(lessonPackageService.getById(packageId));
    }

    @RequiresPermissions("aiedu:lesson-package:add")
    @Log(title = "课时包管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AiLessonPackage lessonPackage) {
        return success(lessonPackageService.add(lessonPackage, SecurityUtils.getUsername()));
    }

    @RequiresPermissions("aiedu:lesson-package:edit")
    @Log(title = "课时包管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AiLessonPackage lessonPackage) {
        return success(lessonPackageService.update(lessonPackage, SecurityUtils.getUsername()));
    }

    @RequiresPermissions("aiedu:lesson-package:remove")
    @Log(title = "课时包管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{packageId}")
    public AjaxResult remove(@PathVariable Long packageId) {
        lessonPackageService.remove(packageId);
        return success();
    }
}
