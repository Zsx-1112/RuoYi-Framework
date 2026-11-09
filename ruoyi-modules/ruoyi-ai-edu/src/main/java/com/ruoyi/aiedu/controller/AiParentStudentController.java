package com.ruoyi.aiedu.controller;

import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.aiedu.domain.AiParentStudent;
import com.ruoyi.aiedu.service.IAiParentStudentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/parent-student")
public class AiParentStudentController extends BaseController {

    private final IAiParentStudentService parentStudentService;

    public AiParentStudentController(IAiParentStudentService parentStudentService) {
        this.parentStudentService = parentStudentService;
    }

    @GetMapping("/by-parent/{parentUserId}")
    public AjaxResult byParent(@PathVariable Long parentUserId) {
        return success(parentStudentService.selectByParent(parentUserId));
    }

    @GetMapping("/by-student/{studentUserId}")
    public AjaxResult byStudent(@PathVariable Long studentUserId) {
        return success(parentStudentService.selectByStudent(studentUserId));
    }

    @GetMapping("/by-class/{classId}")
    public AjaxResult byClass(@PathVariable Long classId) {
        return success(parentStudentService.selectByClassId(classId));
    }

    @GetMapping("/parent-ids/{studentUserId}")
    public AjaxResult parentIds(@PathVariable Long studentUserId) {
        return success(parentStudentService.selectParentIdsByStudent(studentUserId));
    }

    @PostMapping
    public AjaxResult bind(@RequestBody AiParentStudent record) {
        return toAjax(parentStudentService.bindRelation(record));
    }

    @DeleteMapping("/{id}")
    public AjaxResult unbind(@PathVariable Long id) {
        return toAjax(parentStudentService.unbindRelation(id));
    }
}
