package com.ruoyi.aiedu.mapper;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Param;
import com.ruoyi.aiedu.domain.AiEssayRecord;

/**
 * AI作文批改记录Mapper。
 *
 * @author ruoyi
 */
public interface AiEssayRecordMapper {
    int insertAiEssayRecord(AiEssayRecord record);

    AiEssayRecord selectAiEssayRecordByIdAndUser(@Param("recordId") Long recordId, @Param("userId") Long userId);

    int updateAiEssayRecordResult(@Param("recordId") Long recordId, @Param("userId") Long userId,
                                  @Param("resultJson") String resultJson);

    int countCurrentMonth(@Param("userId") Long userId, @Param("beginTime") Date beginTime,
                          @Param("endTime") Date endTime);

    List<AiEssayRecord> selectHistoryPageByUserId(@Param("userId") Long userId,
                                                  @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);

    Long countHistoryByUserId(@Param("userId") Long userId);
}
