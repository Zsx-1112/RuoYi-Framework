package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.vo.AiClassStatVO;

import java.util.List;

import com.ruoyi.aiedu.domain.vo.AiClassStatVO.KnowledgeMastery;
import com.ruoyi.aiedu.domain.vo.AiClassStatVO.ScoreDistribution;
import com.ruoyi.aiedu.domain.vo.AiClassStatVO.TrendPoint;

/**
 * 学情统计服务。
 *
 * @author ruoyi
 */
public interface IAiClassStatService {

    /**
     * 获取班级学情总览。
     *
     * @param teacherUserId 班主任用户ID
     * @param classId       班级ID
     * @return 学情统计 VO
     */
    AiClassStatVO classStat(Long teacherUserId, Long classId);

    /**
     * 知识点掌握度分析。
     */
    List<KnowledgeMastery> knowledgeAnalysis(Long teacherUserId, Long classId);

    /**
     * 成绩分布统计。
     */
    List<ScoreDistribution> scoreDistribution(Long teacherUserId, Long classId);

    /**
     * 长期趋势（日粒度）。
     *
     * @param days 天数，默认30
     */
    List<TrendPoint> trend(Long teacherUserId, Long classId, int days);

    /**
     * 教师所有班级汇总对比。
     */
    List<AiClassStatVO> summaryAll(Long teacherUserId);
}
