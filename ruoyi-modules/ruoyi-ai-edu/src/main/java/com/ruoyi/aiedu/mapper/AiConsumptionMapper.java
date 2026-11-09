package com.ruoyi.aiedu.mapper;

import com.ruoyi.aiedu.domain.AiConsumption;

import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AiConsumptionMapper {
    AiConsumption selectConsumptionById(Long consumptionId);

    List<AiConsumption> selectConsumptionList(AiConsumption consumption);

    List<AiConsumption> selectByStudentAndClass(@Param("studentUserId") Long studentUserId, @Param("classId") Long classId);

    int insertConsumption(AiConsumption consumption);

    int deleteConsumptionById(Long consumptionId);

    AiConsumption selectByStudentAndSession(@Param("studentUserId") Long studentUserId,
                                            @Param("sessionId") Long sessionId);
}
