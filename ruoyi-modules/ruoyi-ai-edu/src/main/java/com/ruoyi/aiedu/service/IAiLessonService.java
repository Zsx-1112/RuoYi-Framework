package com.ruoyi.aiedu.service;

import java.util.Map;
import java.util.function.Consumer;

import com.ruoyi.aiedu.domain.dto.AiLessonGenerateDTO;
import com.ruoyi.aiedu.domain.dto.AiLessonUpdateDTO;
import com.ruoyi.aiedu.domain.vo.AiLessonGenerateVO;

/**
 * AI备课业务服务。
 *
 * @author ruoyi
 */
public interface IAiLessonService {
    AiLessonGenerateVO generate(Long userId, String username, AiLessonGenerateDTO dto);

    AiLessonGenerateVO generateStream(Long userId, String username, AiLessonGenerateDTO dto,
                                      Consumer<Map<String, Object>> streamConsumer);

    AiLessonGenerateVO detail(Long userId, Long recordId);

    AiLessonGenerateVO updateResult(Long userId, String username, AiLessonUpdateDTO dto);
}
