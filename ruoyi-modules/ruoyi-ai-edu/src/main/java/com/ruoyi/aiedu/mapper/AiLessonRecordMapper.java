package com.ruoyi.aiedu.mapper;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Param;
import com.ruoyi.aiedu.domain.AiLessonRecord;

/**
 * AI备课记录Mapper。
 *
 * @author ruoyi
 */
public interface AiLessonRecordMapper {
    int insertAiLessonRecord(AiLessonRecord record);

    AiLessonRecord selectAiLessonRecordByIdAndUser(@Param("recordId") Long recordId, @Param("userId") Long userId);

    // ========== AI-MODIFIED-START ==========
    // 修改时间: 2026-05-29 00:00:00
    // 修改工具: Cursor
    // 修改说明: 新增教案结果更新Mapper接口
    int updateAiLessonRecordResult(@Param("recordId") Long recordId, @Param("userId") Long userId,
                                   @Param("resultJson") String resultJson, @Param("updateBy") String updateBy,
                                   @Param("updateTime") Date updateTime);
    // ========== AI-MODIFIED-END ==========

    int countCurrentMonth(@Param("userId") Long userId, @Param("beginTime") Date beginTime,
                          @Param("endTime") Date endTime);

    List<AiLessonRecord> selectHistoryPageByUserId(@Param("userId") Long userId,
                                                   @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);

    Long countHistoryByUserId(@Param("userId") Long userId);
}
