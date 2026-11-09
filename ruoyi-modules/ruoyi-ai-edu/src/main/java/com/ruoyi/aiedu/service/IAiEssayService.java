package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.dto.AiEssayCorrectDTO;
import com.ruoyi.aiedu.domain.dto.AiEssayUpdateDTO;
import com.ruoyi.aiedu.domain.vo.AiEssayResultVO;

/**
 * AI作文批改业务服务。
 *
 * @author ruoyi
 */
public interface IAiEssayService {
    AiEssayResultVO correct(Long userId, String username, AiEssayCorrectDTO dto);

    AiEssayResultVO detail(Long userId, Long recordId);

    AiEssayResultVO updateResult(Long userId, String username, AiEssayUpdateDTO dto);
}
