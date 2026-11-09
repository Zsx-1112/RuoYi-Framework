package com.ruoyi.aiedu.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.aiedu.domain.AiWarningRule;

/**
 * 预警规则 Mapper。
 *
 * @author ruoyi
 */
public interface AiWarningRuleMapper {
    AiWarningRule selectByRuleId(@Param("ruleId") Long ruleId);

    List<AiWarningRule> selectByClassId(@Param("classId") Long classId);

    List<AiWarningRule> selectEnabledByClassId(@Param("classId") Long classId);

    List<AiWarningRule> selectByTeacherUserId(@Param("teacherUserId") Long teacherUserId);

    List<AiWarningRule> selectEnabledByTeacherUserId(@Param("teacherUserId") Long teacherUserId);

    /**
     * 查询所有已启用的规则（不限教师，扫描引擎用）
     */
    List<AiWarningRule> selectAllEnabled();

    int insertAiWarningRule(AiWarningRule rule);

    int updateAiWarningRule(AiWarningRule rule);

    int updateEnabled(@Param("ruleId") Long ruleId, @Param("enabled") String enabled);

    int deleteByRuleId(@Param("ruleId") Long ruleId);
}
