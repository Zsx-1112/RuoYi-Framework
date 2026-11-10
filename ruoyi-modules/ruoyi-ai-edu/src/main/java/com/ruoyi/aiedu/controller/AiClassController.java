package com.ruoyi.aiedu.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.aiedu.domain.dto.AiClassCreateDTO;
import com.ruoyi.aiedu.domain.dto.AiClassJoinDTO;
import com.ruoyi.aiedu.domain.dto.AiClassUpdateDTO;
import com.ruoyi.aiedu.domain.vo.AiClassInviteVO;
import com.ruoyi.aiedu.domain.vo.AiClassMemberVO;
import com.ruoyi.aiedu.domain.vo.AiClassVO;
import com.ruoyi.aiedu.domain.vo.AiClassStatVO;
import com.ruoyi.aiedu.limiter.AiRateLimiter;
import com.ruoyi.aiedu.service.IAiClassService;
import com.ruoyi.aiedu.service.IAiClassStatService;
import com.ruoyi.aiedu.service.IAiClassInviteService;
import com.ruoyi.aiedu.service.IAiInviteCodeService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.utils.SecurityUtils;

/**
 * 教师协同 - 班级接口。
 *
 * <p>教师侧路径：/teacher/class；学生侧（加入/查询）路径：/student/class。
 * 越权通过 service 内部 {@code teacherUserId} 比对拦截。
 *
 * @author ruoyi
 */
@RestController
public class AiClassController extends BaseController {

    @Autowired
    private IAiClassService aiClassService;

    @Autowired
    private IAiClassStatService aiClassStatService;

    @Autowired
    private IAiClassInviteService aiClassInviteService;

    @Autowired
    private IAiInviteCodeService aiInviteCodeService;

    @Autowired
    private AiRateLimiter aiRateLimiter;

    // -------------------- 教师侧 --------------------

    @Log(title = "班级管理", businessType = BusinessType.INSERT)
    @PostMapping("/teacher/class")
    public AjaxResult createClass(@Validated @RequestBody AiClassCreateDTO dto) {
        aiRateLimiter.enter("ai:teacher:class:create");
        return success(aiClassService.createClass(SecurityUtils.getUserId(), SecurityUtils.getUsername(), dto));
    }

    @GetMapping("/teacher/class/myList")
    public AjaxResult myClasses() {
        return success(aiClassService.myClasses(SecurityUtils.getUserId()));
    }

    @GetMapping("/teacher/class/{classId}")
    public AjaxResult classDetail(@PathVariable Long classId) {
        return success(aiClassService.classDetail(SecurityUtils.getUserId(), classId));
    }

    @GetMapping("/teacher/class/{classId}/members")
    public AjaxResult classMembers(@PathVariable Long classId) {
        List<AiClassMemberVO> list = aiClassService.classMembers(SecurityUtils.getUserId(), classId);
        return success(list);
    }

    @Log(title = "班级管理", businessType = BusinessType.DELETE)
    @PostMapping("/teacher/class/{classId}/dismiss")
    public AjaxResult dismissClass(@PathVariable Long classId) {
        aiRateLimiter.enter("ai:teacher:class:dismiss");
        return success(aiClassService.dismissClass(SecurityUtils.getUserId(), SecurityUtils.getUsername(), classId));
    }

    @Log(title = "班级管理", businessType = BusinessType.UPDATE)
    @PostMapping("/teacher/class/{classId}/update")
    public AjaxResult updateClass(@PathVariable Long classId,
                                  @Validated @RequestBody AiClassUpdateDTO dto) {
        return success(aiClassService.updateClass(SecurityUtils.getUserId(), SecurityUtils.getUsername(), classId, dto));
    }

    @Log(title = "班级管理", businessType = BusinessType.UPDATE)
    @PostMapping("/teacher/class/{classId}/members/{studentUserId}/remove")
    public AjaxResult removeMember(@PathVariable Long classId, @PathVariable Long studentUserId) {
        aiClassService.removeMember(SecurityUtils.getUserId(), classId, studentUserId);
        return success();
    }

    // -------------------- 学生侧 --------------------

    /**
     * 学生加入班级。接口对所有登录用户开放（无角色限制），但 teacher
     * 用户会被 service 拦截。
     */
    @Log(title = "班级管理", businessType = BusinessType.INSERT)
    @PostMapping("/student/class/join")
    public AjaxResult joinClass(@Validated @RequestBody AiClassJoinDTO dto) {
        aiRateLimiter.enter("ai:teacher:class:join");
        return success(aiClassService.joinClass(SecurityUtils.getUserId(), SecurityUtils.getUsername(), dto));
    }

    /**
     * 学生已加入的班级。
     *
     * @param studentUserId 可选：家长查看已绑定孩子的班级；为空则查本人
     */
    @GetMapping("/student/class/joinedList")
    public AjaxResult joinedClasses(@RequestParam(required = false) Long studentUserId) {
        return success(aiClassService.joinedClassesForViewer(SecurityUtils.getUserId(), studentUserId));
    }

    /**
     * 通过邀请码预览班级（已开放无需登录）。
     * 返回班级基础信息，不返回敏感字段。
     */
    @GetMapping("/student/class/previewByCode")
    public AjaxResult previewClassByCode(@RequestParam String code) {
        return success(aiClassService.previewByCode(code));
    }

    @PostMapping("/student/class/leave/{classId}")
    public AjaxResult leaveClass(@PathVariable Long classId) {
        aiClassService.leaveClass(SecurityUtils.getUserId(), classId);
        return success();
    }

    // -------------------- 学情 --------------------

    @GetMapping("/teacher/class/{classId}/stat")
    public AjaxResult classStat(@PathVariable Long classId) {
        return success(aiClassStatService.classStat(SecurityUtils.getUserId(), classId));
    }

    /**
     * 知识点掌握度
     */
    @GetMapping("/teacher/class/{classId}/stat/knowledge")
    public AjaxResult knowledgeStat(@PathVariable Long classId) {
        return success(aiClassStatService.knowledgeAnalysis(SecurityUtils.getUserId(), classId));
    }

    /**
     * 成绩分布
     */
    @GetMapping("/teacher/class/{classId}/stat/distribution")
    public AjaxResult scoreDistribution(@PathVariable Long classId) {
        return success(aiClassStatService.scoreDistribution(SecurityUtils.getUserId(), classId));
    }

    /**
     * 长期趋势
     */
    @GetMapping("/teacher/class/{classId}/stat/trend")
    public AjaxResult trend(@PathVariable Long classId,
                            @RequestParam(defaultValue = "30") int days) {
        return success(aiClassStatService.trend(SecurityUtils.getUserId(), classId, days));
    }

    /**
     * 教师所有班级汇总对比
     */
    @GetMapping("/teacher/class/stats/summary")
    public AjaxResult summaryAll() {
        return success(aiClassStatService.summaryAll(SecurityUtils.getUserId()));
    }

    // -------------------- 邀请二维码 --------------------

    @GetMapping("/teacher/class/{classId}/invite")
    public AjaxResult invite(@PathVariable Long classId,
                             @RequestParam(defaultValue = "320") int width) {
        return success(aiClassInviteService.buildInvite(SecurityUtils.getUserId(), classId, width));
    }

    /**
     * 设置/更新班级邀请码的失效时间。
     * expireAt 为 null 表示永久。
     */
    @PostMapping("/teacher/class/{classId}/invite/expire")
    public AjaxResult setInviteExpire(@PathVariable Long classId,
                                      @RequestParam(required = false) String expireAt) {
        java.util.Date date = null;
        if (expireAt != null && !expireAt.isEmpty()) {
            // 使用北京时间（Asia/Shanghai）解析本地时间字符串
            java.time.LocalDateTime ldt = java.time.LocalDateTime.parse(
                    expireAt.replace("Z", ""),
                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
            date = java.util.Date.from(ldt.atZone(java.time.ZoneId.of("Asia/Shanghai")).toInstant());
        }
        return success(aiInviteCodeService.setExpireTime(SecurityUtils.getUserId(), classId, date));
    }
}
