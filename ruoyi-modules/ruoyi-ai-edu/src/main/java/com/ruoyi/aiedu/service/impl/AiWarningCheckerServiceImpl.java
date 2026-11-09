package com.ruoyi.aiedu.service.impl;

import static com.ruoyi.aiedu.constant.AiWarningRuleType.MISS_DEADLINE;
import static com.ruoyi.aiedu.constant.AiWarningRuleType.SCORE_DROP;
import static com.ruoyi.aiedu.constant.AiWarningRuleType.SCORE_LOW;
import static com.ruoyi.aiedu.constant.AiWarningRuleType.SUBMISSION_RATE;
import static com.ruoyi.aiedu.util.AiValueUtils.toDouble;
import static com.ruoyi.aiedu.util.AiValueUtils.toInt;
import static com.ruoyi.aiedu.util.AiValueUtils.toLong;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiWarningRecord;
import com.ruoyi.aiedu.domain.AiWarningRule;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiWarningRecordMapper;
import com.ruoyi.aiedu.mapper.AiWarningRuleMapper;
import com.ruoyi.aiedu.service.IAiTeacherNotifyService;
import com.ruoyi.aiedu.service.IAiWarningCheckerService;

import static com.ruoyi.aiedu.service.IAiTeacherNotifyService.EVENT_WARNING;

/**
 * 预警扫描引擎实现。
 *
 * <p>设计原则：
 * 1. 只扫描 enabled = '1' 的规则
 * 2. 每条规则对每个学生 24h 内只生成一条预警（防重复）
 * 3. 通过 SSE 实时推送高危预警
 *
 * @author ruoyi
 */
@Service
public class AiWarningCheckerServiceImpl implements IAiWarningCheckerService {

    private static final Logger log = LoggerFactory.getLogger(AiWarningCheckerServiceImpl.class);

    /**
     * 重复预警抑制窗口（24 小时）
     */
    private static final int DUPLICATE_WINDOW_HOURS = 24;

    @Autowired
    private AiWarningRuleMapper aiWarningRuleMapper;

    @Autowired
    private AiWarningRecordMapper aiWarningRecordMapper;

    @Autowired
    private AiClassMapper aiClassMapper;

    @Autowired
    private IAiTeacherNotifyService notifyService;

    /**
     * 扫描所有启用了预警规则的班级。
     */
    @Override
    public void scanAllClasses() {
        List<AiWarningRule> allRules = aiWarningRuleMapper.selectAllEnabled();
        // 按 classId 去重后扫描
        allRules.stream()
                .map(AiWarningRule::getClassId)
                .distinct()
                .forEach(classId -> {
                    AiClass cls = aiClassMapper.selectByClassId(classId);
                    if (cls != null) {
                        scanClass(classId, cls.getTeacherUserId());
                    }
                });
    }

    /**
     * 扫描指定班级的所有预警规则。
     *
     * @param classId       班级ID
     * @param teacherUserId 教师用户ID，用于推送通知
     */
    @Override
    public void scanClass(Long classId, Long teacherUserId) {
        List<AiWarningRule> rules = aiWarningRuleMapper.selectEnabledByClassId(classId);
        if (rules.isEmpty()) {
            return;
        }

        for (AiWarningRule rule : rules) {
            try {
                scanByRule(rule, teacherUserId);
            } catch (Exception e) {
                log.error("扫描预警规则失败 ruleId={}, classId={}", rule.getRuleId(), classId, e);
            }
        }
    }

    /**
     * 按单条规则扫描风险学生，生成预警记录并通过SSE推送。
     *
     * @param rule          预警规则
     * @param teacherUserId 教师用户ID
     */
    private void scanByRule(AiWarningRule rule, Long teacherUserId) {
        String ruleType = rule.getRuleType();
        List<Map<String, Object>> riskyStudents;

        switch (ruleType) {
            case SUBMISSION_RATE:
                riskyStudents = aiWarningRecordMapper.scanLowSubmissionRate(
                        rule.getClassId(), rule.getThreshold());
                break;
            case SCORE_LOW:
                riskyStudents = aiWarningRecordMapper.scanLowScore(
                        rule.getClassId(), rule.getThreshold());
                break;
            case SCORE_DROP:
                riskyStudents = aiWarningRecordMapper.scanScoreDrop(
                        rule.getClassId(), rule.getConsecutiveTimes());
                break;
            case MISS_DEADLINE:
                riskyStudents = aiWarningRecordMapper.scanMissDeadline(
                        rule.getClassId(), rule.getConsecutiveTimes());
                break;
            default:
                log.warn("未知规则类型: {}", ruleType);
                return;
        }

        if (riskyStudents == null || riskyStudents.isEmpty()) {
            return;
        }

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.HOUR, -DUPLICATE_WINDOW_HOURS);
        Date since = cal.getTime();

        for (Map<String, Object> student : riskyStudents) {
            Long studentUserId = toLong(student.get("studentUserId"));
            if (studentUserId == null) {
                continue;
            }

            // 去重检查
            int recent = aiWarningRecordMapper.countRecentByRule(
                    rule.getClassId(), ruleType, studentUserId, since);
            if (recent > 0) {
                continue;
            }

            // 构建预警消息
            String warningMsg = buildWarningMsg(ruleType, student);
            String severity = determineSeverity(ruleType, student);

            AiWarningRecord record = new AiWarningRecord();
            record.setClassId(rule.getClassId());
            record.setRuleId(rule.getRuleId());
            record.setRuleType(ruleType);
            record.setStudentUserId(studentUserId);
            record.setWarningValue(extractWarningValue(ruleType, student));
            record.setWarningMsg(warningMsg);
            record.setSeverity(severity);
            record.setStatus("UNREAD");
            record.setCreateTime(new Date());

            aiWarningRecordMapper.insertAiWarningRecord(record);

            // SSE 推送
            Map<String, Object> payload = new HashMap<>();
            payload.put("recordId", record.getRecordId());
            payload.put("ruleType", ruleType);
            payload.put("studentUserId", studentUserId);
            payload.put("warningMsg", warningMsg);
            payload.put("severity", severity);
            payload.put("classId", rule.getClassId());
            notifyService.publish(teacherUserId, EVENT_WARNING, payload);

            log.info("预警已生成: classId={}, studentId={}, type={}, severity={}",
                    rule.getClassId(), studentUserId, ruleType, severity);
        }
    }

    /**
     * 根据规则类型和风险学生数据构建预警消息。
     *
     * @param ruleType 规则类型
     * @param student  风险学生数据
     * @return 预警消息文本
     */
    private String buildWarningMsg(String ruleType, Map<String, Object> student) {
        switch (ruleType) {
            case SUBMISSION_RATE:
                return "提交率偏低（" + toInt(student.get("actualSubmit")) + "/"
                        + toInt(student.get("totalAssignment")) + "）";
            case SCORE_LOW:
                return "平均分偏低（" + String.format("%.1f", toDouble(student.get("avgScore"))) + "分）";
            case SCORE_DROP:
                return "成绩持续下降（连续" + toInt(student.get("dropTimes")) + "次下滑）";
            case MISS_DEADLINE:
                return "连续缺交作业（已缺交" + toInt(student.get("missCount")) + "次）";
            default:
                return "触发预警规则";
        }
    }

    /**
     * 根据规则类型和风险学生数据判断预警严重级别。
     *
     * @param ruleType 规则类型
     * @param student  风险学生数据
     * @return 严重级别（HIGH / MEDIUM / LOW）
     */
    private String determineSeverity(String ruleType, Map<String, Object> student) {
        // 基于阈值偏离程度决定严重度
        switch (ruleType) {
            case SCORE_LOW: {
                double avg = toDouble(student.get("avgScore"));
                if (avg < 40) return "HIGH";
                if (avg < 60) return "MEDIUM";
                return "LOW";
            }
            case MISS_DEADLINE: {
                int missCount = toInt(student.get("missCount"));
                if (missCount >= 5) return "HIGH";
                if (missCount >= 3) return "MEDIUM";
                return "LOW";
            }
            case SUBMISSION_RATE: {
                double rate = toDouble(student.get("actualSubmit"))
                        / Math.max(toInt(student.get("totalAssignment")), 1) * 100;
                if (rate < 30) return "HIGH";
                if (rate < 50) return "MEDIUM";
                return "LOW";
            }
            default:
                return "MEDIUM";
        }
    }

    /**
     * 提取预警数值（用于记录和展示）。
     *
     * @param ruleType 规则类型
     * @param student  风险学生数据
     * @return 预警数值
     */
    private Double extractWarningValue(String ruleType, Map<String, Object> student) {
        switch (ruleType) {
            case SUBMISSION_RATE:
                double rate = toDouble(student.get("actualSubmit"))
                        / Math.max(toInt(student.get("totalAssignment")), 1) * 100;
                return Math.round(rate * 100.0) / 100.0;
            case SCORE_LOW:
                return Math.round(toDouble(student.get("avgScore")) * 100.0) / 100.0;
            case SCORE_DROP:
                return (double) toInt(student.get("dropTimes"));
            case MISS_DEADLINE:
                return (double) toInt(student.get("missCount"));
            default:
                return 0d;
        }
    }

}
