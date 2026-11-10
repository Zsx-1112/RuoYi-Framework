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
}
