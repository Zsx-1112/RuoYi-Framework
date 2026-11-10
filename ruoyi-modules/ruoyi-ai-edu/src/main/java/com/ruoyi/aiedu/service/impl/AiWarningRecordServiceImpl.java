package com.ruoyi.aiedu.service.impl;

import static com.ruoyi.aiedu.constant.AiWarningRuleType.MISS_DEADLINE;
import static com.ruoyi.aiedu.constant.AiWarningRuleType.SCORE_DROP;
import static com.ruoyi.aiedu.constant.AiWarningRuleType.SCORE_LOW;
import static com.ruoyi.aiedu.constant.AiWarningRuleType.SUBMISSION_RATE;
import static com.ruoyi.aiedu.util.AiValueUtils.toDouble;
import static com.ruoyi.aiedu.util.AiValueUtils.toInt;
import static com.ruoyi.aiedu.util.AiValueUtils.toLong;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.vo.AiWarningDetailVO;
import com.ruoyi.aiedu.domain.vo.AiWarningOverviewVO;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiWarningRecordMapper;
import com.ruoyi.aiedu.service.IAiWarningRecordService;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 预警记录服务实现。
 *
 * @author ruoyi
 */
@Service
public class AiWarningRecordServiceImpl implements IAiWarningRecordService {

    private static final String STATUS_UNREAD = "UNREAD";
    private static final String STATUS_HANDLED = "HANDLED";
    private static final String STATUS_IGNORED = "IGNORED";

    @Autowired
    private AiWarningRecordMapper aiWarningRecordMapper;

    @Autowired
    private AiClassMapper aiClassMapper;

    /**
     * 查询教师所有班级的预警概览统计。
     *
     * @param teacherUserId 教师用户ID
     * @return 预警概览列表
     */
    @Override
    public List<AiWarningOverviewVO> overview(Long teacherUserId) {
        List<Map<String, Object>> rows = aiWarningRecordMapper.selectOverviewByTeacher(teacherUserId);
        List<AiWarningOverviewVO> result = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            AiWarningOverviewVO vo = new AiWarningOverviewVO();
            vo.setClassId(toLong(row.get("classId")));
            vo.setClassName(toString(row.get("className")));
            vo.setTotalUnread(toInt(row.get("totalUnread")));
            vo.setHighCount(toInt(row.get("highCount")));
            vo.setMediumCount(toInt(row.get("mediumCount")));
            vo.setLowCount(toInt(row.get("lowCount")));
            result.add(vo);
        }
        return result;
    }

    /**
     * 查询预警记录列表，支持按班级、规则类型、严重级别、状态过滤。
     *
     * @param teacherUserId 教师用户ID
     * @param classId       班级ID（可选）
     * @param ruleType      规则类型（可选）
     * @param severity      严重级别（可选）
     * @param status        状态（可选）
     * @return 预警详情列表
     */
    @Override
    public List<AiWarningDetailVO> listRecords(Long teacherUserId, Long classId, String ruleType,
                                               String severity, String status) {
        List<Map<String, Object>> rows = aiWarningRecordMapper.selectWarningList(
                teacherUserId, classId, ruleType, severity, status);
        List<AiWarningDetailVO> result = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            result.add(mapToDetail(row));
        }
        return result;
    }

    /**
     * 获取预警记录详情。
     *
     * @param teacherUserId 教师用户ID
     * @param recordId      预警记录ID
     * @return 预警详情
     * @throws ServiceException 如果记录不存在或教师无权访问
     */
    @Override
    public AiWarningDetailVO getDetail(Long teacherUserId, Long recordId) {
        Map<String, Object> row = requireOwnedDetail(teacherUserId, recordId);
        return mapToDetail(row);
    }

    /**
     * 处理预警记录，更新状态为已处理。
     *
     * @param teacherUserId 教师用户ID
     * @param recordId      预警记录ID
     * @param handleNote    处理备注
     * @throws ServiceException 如果记录不存在或教师无权操作
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleRecord(Long teacherUserId, Long recordId, String handleNote) {
        Map<String, Object> row = requireOwnedDetail(teacherUserId, recordId);
        requireOpenStatus(row);
        int rows = aiWarningRecordMapper.updateStatus(recordId, STATUS_HANDLED, String.valueOf(teacherUserId),
                new Date(), handleNote != null ? handleNote : "");
        if (rows == 0) {
            throw new ServiceException("该预警已被处理，请刷新后重试");
        }
    }

    /**
     * 标记为误报/忽略，避免同一规则反复打扰教师。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ignoreRecord(Long teacherUserId, Long recordId, String handleNote) {
        Map<String, Object> row = requireOwnedDetail(teacherUserId, recordId);
        requireOpenStatus(row);
        int rows = aiWarningRecordMapper.updateStatus(recordId, STATUS_IGNORED, String.valueOf(teacherUserId),
                new Date(), handleNote != null ? handleNote : "");
        if (rows == 0) {
            throw new ServiceException("该预警已被处理，请刷新后重试");
        }
    }

    /**
     * 标记单条预警为已读（详情页打开时调用）。
     */
    @Override
    public void markRead(Long teacherUserId, Long recordId) {
        Map<String, Object> row = requireOwnedDetail(teacherUserId, recordId);
        if (!STATUS_UNREAD.equals(toString(row.get("status")))) {
            return;
        }
        aiWarningRecordMapper.markRead(recordId);
    }

    /**
     * 批量标记已读，可限定班级。
     */
    @Override
    public int markAllRead(Long teacherUserId, Long classId) {
        if (classId != null) {
            AiClass cls = aiClassMapper.selectByClassId(classId);
            if (cls == null) {
                throw new ServiceException("班级不存在");
            }
            if (!teacherUserId.equals(cls.getTeacherUserId())) {
                throw new ServiceException("无权操作该班级的预警");
            }
        }
        return aiWarningRecordMapper.markAllReadByTeacher(teacherUserId, classId);
    }

    /**
     * 校验预警记录仍处于可流转状态（未读/已读）。
     */
    private void requireOpenStatus(Map<String, Object> row) {
        String status = toString(row.get("status"));
        if (STATUS_HANDLED.equals(status)) {
            throw new ServiceException("该预警已处理，无需重复操作");
        }
        if (STATUS_IGNORED.equals(status)) {
            throw new ServiceException("该预警已标记为误报，无需重复操作");
        }
    }

    /**
     * 查询预警记录详情并校验教师对所属班级的所有权。
     *
     * @param teacherUserId 教师用户ID
     * @param recordId      预警记录ID
     * @return 预警详情原始行
     * @throws ServiceException 如果记录不存在或教师无权访问
     */
    private Map<String, Object> requireOwnedDetail(Long teacherUserId, Long recordId) {
        Map<String, Object> row = aiWarningRecordMapper.selectWarningDetail(recordId);
        if (row == null) {
            throw new ServiceException("预警记录不存在");
        }
        Long ownerUserId = toLong(row.get("teacherUserId"));
        if (ownerUserId == null || !ownerUserId.equals(teacherUserId)) {
            throw new ServiceException("无权访问该预警记录");
        }
        return row;
    }

    /**
     * 统计教师未读预警数量。
     *
     * @param teacherUserId 教师用户ID
     * @return 未读预警数量
     */
    @Override
    public int countUnread(Long teacherUserId) {
        return aiWarningRecordMapper.countUnreadByTeacher(teacherUserId);
    }

    /**
     * 将数据库查询结果映射为预警详情视图对象。
     *
     * @param row 数据库查询结果
     * @return 预警详情视图对象
     */
    private AiWarningDetailVO mapToDetail(Map<String, Object> row) {
        AiWarningDetailVO vo = new AiWarningDetailVO();
        vo.setRecordId(toLong(row.get("recordId")));
        vo.setClassId(toLong(row.get("classId")));
        vo.setClassName(toString(row.get("className")));
        vo.setStudentUserId(toLong(row.get("studentUserId")));
        vo.setRuleType(toString(row.get("ruleType")));
        vo.setRuleTypeLabel(buildRuleTypeLabel(toString(row.get("ruleType"))));
        vo.setWarningValue(toDouble(row.get("warningValue")));
        vo.setWarningMsg(toString(row.get("warningMsg")));
        vo.setSeverity(toString(row.get("severity")));
        vo.setStatus(toString(row.get("status")));
        vo.setCreateTime((Date) row.get("createTime"));
        vo.setHandledBy(toString(row.get("handledBy")));
        vo.setHandleTime((Date) row.get("handleTime"));
        vo.setHandleNote(toString(row.get("handleNote")));
        return vo;
    }

    /**
     * 根据规则类型构建中文标签。
     *
     * @param ruleType 规则类型
     * @return 中文标签
     */
    private String buildRuleTypeLabel(String ruleType) {
        if (ruleType == null) {
            return "";
        }
        switch (ruleType) {
            case SUBMISSION_RATE:
                return "提交率过低";
            case SCORE_DROP:
                return "成绩持续下降";
            case MISS_DEADLINE:
                return "连续缺交作业";
            case SCORE_LOW:
                return "成绩低于阈值";
            default:
                return ruleType;
        }
    }

    /**
     * 安全地将 Object 转换为 String。
     *
     * @param v 原始对象
     * @return 非空字符串，转换失败返回空字符串
     */
    private static String toString(Object v) {
        return v == null ? "" : v.toString();
    }
}
