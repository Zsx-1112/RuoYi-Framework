package com.ruoyi.aiedu.service;

import java.util.Map;

import com.ruoyi.aiedu.domain.dto.AiQuestionGenerateDTO;
import com.ruoyi.aiedu.domain.dto.AiQuestionRegenerateDTO;
import com.ruoyi.aiedu.domain.dto.AiQuestionSaveBankDTO;
import com.ruoyi.aiedu.domain.dto.AiQuestionUpdateDTO;
import com.ruoyi.aiedu.domain.vo.AiQuestionGenerateVO;
import com.ruoyi.aiedu.domain.vo.AiQuestionItemVO;

/**
 * AI出题业务服务。
 *
 * @author ruoyi
 */
public interface IAiQuestionService {
    AiQuestionGenerateVO generate(Long userId, String username, AiQuestionGenerateDTO dto);

    AiQuestionItemVO regenerate(Long userId, String username, AiQuestionRegenerateDTO dto);

    Map<String, Object> saveBank(Long userId, String username, AiQuestionSaveBankDTO dto);

    Map<String, Object> myBank(Long userId, Integer pageNum, Integer pageSize);

    AiQuestionGenerateVO detail(Long userId, Long recordId);

    AiQuestionGenerateVO updateResult(Long userId, String username, AiQuestionUpdateDTO dto);

    void deleteBankItem(Long userId, Long bankId);
}
