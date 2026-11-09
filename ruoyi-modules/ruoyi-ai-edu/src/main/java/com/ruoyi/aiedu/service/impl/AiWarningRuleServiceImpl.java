package com.ruoyi.aiedu.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiWarningRule;
import com.ruoyi.aiedu.domain.dto.AiWarningRuleCreateDTO;
import com.ruoyi.aiedu.domain.dto.AiWarningRuleUpdateDTO;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiWarningRuleMapper;
import com.ruoyi.aiedu.service.IAiWarningRuleService;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 预警规则管理服务实现。
 *
 * @author ruoyi
 */
@Service
public class AiWarningRuleServiceImpl implements IAiWarningRuleService {

    @Autowired
    private AiWarningRuleMapper aiWarningRuleMapper;

    @Autowired
    private AiClassMapper aiClassMapper;

    /**
     * 创建预警规则，校验班级存在性和教师权限。
     *
     * @param teacherUserId 教师用户ID
     * @param username      用户名
     * @param dto           创建参数
     * @return 创建的预警规则
     * @throws ServiceException 如果班级不存在或无权操作
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiWarningRule createRule(Long teacherUserId, String username, AiWarningRuleCreateDTO dto) {
        validateClassOwnership(teacherUserId, dto.getClassId());

        AiWarningRule rule = new AiWarningRule();
        rule.setClassId(dto.getClassId());
        rule.setTeacherUserId(teacherUserId);
        rule.setRuleType(dto.getRuleType());
        rule.setThreshold(dto.getThreshold());
        rule.setConsecutiveTimes(dto.getConsecutiveTimes() != null ? dto.getConsecutiveTimes() : 1);
        rule.setEnabled("1");
        rule.setRemark(dto.getRemark() != null ? dto.getRemark() : "");
        rule.setCreateBy(username);
        rule.setCreateTime(new Date());
        rule.setUpdateBy(username);
        rule.setUpdateTime(new Date());

        aiWarningRuleMapper.insertAiWarningRule(rule);
        return rule;
    }

    /**
     * 更新预警规则（阈值、连续次数、备注）。
     *
     * @param teacherUserId 教师用户ID
     * @param ruleId        规则ID
     * @param dto           更新参数
     * @return 更新后的预警规则
     * @throws ServiceException 如果规则不存在或无权操作
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiWarningRule updateRule(Long teacherUserId, Long ruleId, AiWarningRuleUpdateDTO dto) {
        AiWarningRule rule = validateOwnership(teacherUserId, ruleId);
        if (dto.getThreshold() != null) {
            rule.setThreshold(dto.getThreshold());
        }
        if (dto.getConsecutiveTimes() != null) {
            rule.setConsecutiveTimes(dto.getConsecutiveTimes());
        }
        if (dto.getRemark() != null) {
            rule.setRemark(dto.getRemark());
        }
        aiWarningRuleMapper.updateAiWarningRule(rule);
        return rule;
    }

    /**
     * 启用或禁用预警规则。
     *
     * @param teacherUserId 教师用户ID
     * @param ruleId        规则ID
     * @param enabled       "1" 启用，"0" 禁用
     * @throws ServiceException 如果规则不存在或无权操作
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleRule(Long teacherUserId, Long ruleId, String enabled) {
        validateOwnership(teacherUserId, ruleId);
        aiWarningRuleMapper.updateEnabled(ruleId, enabled);
    }

    /**
     * 删除预警规则。
     *
     * @param teacherUserId 教师用户ID
     * @param ruleId        规则ID
     * @throws ServiceException 如果规则不存在或无权操作
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRule(Long teacherUserId, Long ruleId) {
        validateOwnership(teacherUserId, ruleId);
        aiWarningRuleMapper.deleteByRuleId(ruleId);
    }

    /**
     * 查询预警规则列表，可按班级过滤。
     *
     * @param teacherUserId 教师用户ID
     * @param classId       班级ID（可选，为空则查询该教师所有规则）
     * @return 预警规则列表
     */
    @Override
    public List<AiWarningRule> listRules(Long teacherUserId, Long classId) {
        if (classId != null) {
            validateClassOwnership(teacherUserId, classId);
            return aiWarningRuleMapper.selectByClassId(classId);
        }
        return aiWarningRuleMapper.selectByTeacherUserId(teacherUserId);
    }

    /**
     * 校验班级存在性与教师所有权。
     *
     * @param teacherUserId 教师用户ID
     * @param classId       班级ID
     * @throws ServiceException 如果班级不存在或无权访问
     */
    private void validateClassOwnership(Long teacherUserId, Long classId) {
        AiClass cls = aiClassMapper.selectByClassId(classId);
        if (cls == null) {
            throw new ServiceException("班级不存在");
        }
        if (!teacherUserId.equals(cls.getTeacherUserId())) {
            throw new ServiceException("无权访问该班级");
        }
    }

    /**
     * 获取预警规则详情。
     *
     * @param teacherUserId 教师用户ID
     * @param ruleId        规则ID
     * @return 预警规则
     * @throws ServiceException 如果规则不存在或无权操作
     */
    @Override
    public AiWarningRule getRule(Long teacherUserId, Long ruleId) {
        return validateOwnership(teacherUserId, ruleId);
    }

    /**
     * 校验规则存在性和教师所有权。
     *
     * @param teacherUserId 教师用户ID
     * @param ruleId        规则ID
     * @return 预警规则
     * @throws ServiceException 如果规则不存在或无权操作
     */
    private AiWarningRule validateOwnership(Long teacherUserId, Long ruleId) {
        AiWarningRule rule = aiWarningRuleMapper.selectByRuleId(ruleId);
        if (rule == null) {
            throw new ServiceException("预警规则不存在");
        }
        if (!teacherUserId.equals(rule.getTeacherUserId())) {
            throw new ServiceException("无权操作该规则");
        }
        return rule;
    }
}
