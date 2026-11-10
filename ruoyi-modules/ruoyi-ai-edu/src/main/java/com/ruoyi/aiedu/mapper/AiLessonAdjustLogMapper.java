package com.ruoyi.aiedu.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.aiedu.domain.AiLessonAdjustLog;

/**
 * 课时调整流水 Mapper。
 *
 * @author ruoyi
 */
public interface AiLessonAdjustLogMapper {
    int insertLog(AiLessonAdjustLog log);

    List<AiLessonAdjustLog> selectLogs(@Param("classId") Long classId,
                                       @Param("studentUserId") Long studentUserId);
}
