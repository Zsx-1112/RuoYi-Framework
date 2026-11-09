package com.ruoyi.aiedu.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.aiedu.domain.AiPlanRight;

/**
 * AI 套餐权益 Mapper。
 *
 * @author ruoyi
 */
public interface AiPlanRightMapper {
    List<AiPlanRight> selectByPlanId(@Param("planId") Long planId);

    /**
     * 批量查询多个套餐的权益。
     *
     * @param planIds 套餐ID列表
     * @return 权益列表（按套餐分组、组内按展示顺序）
     */
    List<AiPlanRight> selectByPlanIds(@Param("planIds") List<Long> planIds);

    int insertPlanRight(AiPlanRight right);

    /**
     * 批量插入套餐权益（一次多值 INSERT）。
     *
     * @param list 权益列表
     * @return 影响行数
     */
    int insertPlanRightBatch(@Param("list") List<AiPlanRight> list);

    int updatePlanRight(AiPlanRight right);

    int deleteByPlanId(@Param("planId") Long planId);
}
