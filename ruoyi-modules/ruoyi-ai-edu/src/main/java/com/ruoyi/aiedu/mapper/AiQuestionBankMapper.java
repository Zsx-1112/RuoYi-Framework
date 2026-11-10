package com.ruoyi.aiedu.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import com.ruoyi.aiedu.domain.AiQuestionBank;

/**
 * AI题库Mapper。
 *
 * @author ruoyi
 */
public interface AiQuestionBankMapper {
    int insertBatch(@Param("list") List<AiQuestionBank> list);

    int countByUserId(@Param("userId") Long userId);

    List<AiQuestionBank> selectByUserId(@Param("userId") Long userId, @Param("offset") int offset,
                                        @Param("pageSize") int pageSize);

    int deleteByBankIdAndUserId(@Param("bankId") Long bankId, @Param("userId") Long userId);

    /**
     * 按主键查询题库条目（同时校验归属），用于布置作业时确认来源属于当前教师。
     *
     * @param bankId 题库条目ID
     * @param userId 用户ID
     * @return 题库条目，不存在或不属于该用户时返回 null
     */
    AiQuestionBank selectByBankIdAndUserId(@Param("bankId") Long bankId, @Param("userId") Long userId);

    /**
     * 查询某条出题记录已入库的全部题目，用于「保存到题库」的幂等判断。
     *
     * @param recordId 出题记录ID
     * @param userId   用户ID
     * @return 已入库的题库条目
     */
    List<AiQuestionBank> selectByRecordIdAndUserId(@Param("recordId") Long recordId, @Param("userId") Long userId);

    /**
     * 按题库主键覆盖题目 JSON。
     * <p>
     * 重复保存时更新而不是删除重建，保证已引用该题目的作业来源不失效。
     *
     * @param bankId       题库条目ID
     * @param userId       用户ID（同时作为归属校验）
     * @param questionJson 最新题目 JSON
     * @return 影响行数，0 表示条目不存在或不属于该用户
     */
    int updateQuestionJsonByBankId(@Param("bankId") Long bankId, @Param("userId") Long userId,
                                   @Param("questionJson") String questionJson);
}
