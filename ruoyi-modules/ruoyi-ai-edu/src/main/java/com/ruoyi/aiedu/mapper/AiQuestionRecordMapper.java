package com.ruoyi.aiedu.mapper;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Param;
import com.ruoyi.aiedu.domain.AiQuestionRecord;

/**
 * AI出题记录Mapper。
 *
 * @author ruoyi
 */
public interface AiQuestionRecordMapper {
    int insertAiQuestionRecord(AiQuestionRecord record);

    AiQuestionRecord selectAiQuestionRecordByIdAndUser(@Param("recordId") Long recordId, @Param("userId") Long userId);

    int updateAiQuestionRecordResult(@Param("recordId") Long recordId, @Param("userId") Long userId,
                                     @Param("resultJson") String resultJson, @Param("updateBy") String updateBy,
                                     @Param("updateTime") Date updateTime);

    int countCurrentMonth(@Param("userId") Long userId, @Param("beginTime") Date beginTime,
                          @Param("endTime") Date endTime);

    List<AiQuestionRecord> selectHistoryPageByUserId(@Param("userId") Long userId,
                                                     @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);

    Long countHistoryByUserId(@Param("userId") Long userId);
}
