package com.ruoyi.aiedu.service;

import java.util.List;

import com.ruoyi.aiedu.domain.AiWarningRule;
import com.ruoyi.aiedu.domain.dto.AiWarningRuleCreateDTO;
import com.ruoyi.aiedu.domain.dto.AiWarningRuleUpdateDTO;

/**
 * 预警规则管理服务。
 *
 * @author ruoyi
 */
public interface IAiWarningRuleService {

    AiWarningRule createRule(Long teacherUserId, String username, AiWarningRuleCreateDTO dto);

    AiWarningRule updateRule(Long teacherUserId, Long ruleId, AiWarningRuleUpdateDTO dto);

    void toggleRule(Long teacherUserId, Long ruleId, String enabled);

    void deleteRule(Long teacherUserId, Long ruleId);

    List<AiWarningRule> listRules(Long teacherUserId, Long classId);

    AiWarningRule getRule(Long teacherUserId, Long ruleId);
}
