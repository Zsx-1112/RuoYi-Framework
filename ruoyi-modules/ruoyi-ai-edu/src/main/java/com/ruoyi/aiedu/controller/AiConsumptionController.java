package com.ruoyi.aiedu.controller;

import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.aiedu.domain.AiConsumption;
import com.ruoyi.aiedu.mapper.AiParentStudentMapper;
import com.ruoyi.aiedu.service.IAiConsumptionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/consumption")
public class AiConsumptionController extends BaseController {

    private final IAiConsumptionService consumptionService;

    private final AiParentStudentMapper parentStudentMapper;

    public AiConsumptionController(IAiConsumptionService consumptionService,
                                   AiParentStudentMapper parentStudentMapper) {
        this.consumptionService = consumptionService;
        this.parentStudentMapper = parentStudentMapper;
    }

    /**
     * 校验当前用户可操作该班级的扣课：班级教师或管理员。
     *
     * @param classId 班级ID
     * @throws ServiceException 无权限
     */
    private void checkAccess(Long classId) {
        if (SecurityUtils.isAdmin()) {
            return;
        }
        if (!consumptionService.isClassTeacher(SecurityUtils.getUserId(), classId)) {
            throw new ServiceException("无权操作该班级的扣课");
        }
    }

    /**
     * 校验当前用户可查看该学生的课时消耗：本人、管理员、班级教师或该学生家长。
     *
     * @param studentUserId 学生用户ID
     * @param classId       班级ID
     * @throws ServiceException 无权限
     */
    private void checkStudentAccess(Long studentUserId, Long classId) {
        Long currentUserId = SecurityUtils.getUserId();
        if (SecurityUtils.isAdmin() || Objects.equals(studentUserId, currentUserId)) {
            return;
        }
        if (consumptionService.isClassTeacher(currentUserId, classId)) {
            return;
        }
        if (parentStudentMapper.selectByParentAndStudent(currentUserId, studentUserId) != null) {
            return;
        }
        throw new ServiceException("无权查看该学生的课时消耗");
    }

    @GetMapping("/student")
    public AjaxResult studentConsumption(@RequestParam Long studentUserId, @RequestParam Long classId) {
        checkStudentAccess(studentUserId, classId);
        return success(consumptionService.selectStudentConsumption(studentUserId, classId));
    }

    @GetMapping("/list")
    public TableDataInfo list(AiConsumption consumption) {
        // 非管理员限定为：自己的消耗记录，或自己所带班级的记录
        if (!SecurityUtils.isAdmin()) {
            consumption.setScopeUserId(SecurityUtils.getUserId());
        }
        startPage();
        List<AiConsumption> list = consumptionService.selectConsumptionList(consumption);
        return getDataTable(list);
    }

    @PostMapping("/deduct")
    public AjaxResult deduct(@RequestParam Long studentUserId, @RequestParam Long classId,
                             @RequestParam Long sessionId, @RequestParam(defaultValue = "ATTENDANCE") String source) {
        checkAccess(classId);
        return toAjax(consumptionService.deductLesson(studentUserId, classId, sessionId, source));
    }

    @PostMapping("/refund/{consumptionId}")
    public AjaxResult refund(@PathVariable Long consumptionId) {
        // 消耗记录的 classId 由服务端读取后再鉴权，避免客户端指定
        return toAjax(consumptionService.refundLesson(consumptionId, SecurityUtils.getUserId(),
                SecurityUtils.isAdmin()));
    }
}
