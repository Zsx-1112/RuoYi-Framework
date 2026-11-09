package com.ruoyi.aiedu.controller;

import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.InnerAuth;
import com.ruoyi.common.security.annotation.RequiresRoles;
import com.ruoyi.aiedu.domain.AiSemester;
import com.ruoyi.aiedu.service.IAiSemesterService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/semester")
public class AiSemesterController extends BaseController {

    private final IAiSemesterService semesterService;

    public AiSemesterController(IAiSemesterService semesterService) {
        this.semesterService = semesterService;
    }

    @GetMapping("/list")
    public TableDataInfo list(AiSemester semester) {
        startPage();
        List<AiSemester> list = semesterService.selectSemesterList(semester);
        return getDataTable(list);
    }

    @InnerAuth
    @GetMapping("/active")
    public AjaxResult active() {
        return success(semesterService.selectActiveSemesters());
    }

    @GetMapping("/{semesterId}")
    public AjaxResult getInfo(@PathVariable Long semesterId) {
        return success(semesterService.selectSemesterById(semesterId));
    }

    @RequiresRoles("admin")
    @PostMapping
    public AjaxResult add(@RequestBody AiSemester semester) {
        return toAjax(semesterService.insertSemester(semester));
    }

    @RequiresRoles("admin")
    @PutMapping
    public AjaxResult edit(@RequestBody AiSemester semester) {
        return toAjax(semesterService.updateSemester(semester));
    }

    @RequiresRoles("admin")
    @DeleteMapping("/{semesterId}")
    public AjaxResult remove(@PathVariable Long semesterId) {
        return toAjax(semesterService.deleteSemesterById(semesterId));
    }
}
