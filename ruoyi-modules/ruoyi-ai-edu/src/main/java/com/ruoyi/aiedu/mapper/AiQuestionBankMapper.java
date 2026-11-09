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
}
