package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.dto.AiHistoryQueryDTO;
import com.ruoyi.aiedu.domain.vo.AiHistoryItemVO;
import com.ruoyi.aiedu.domain.vo.AiHistoryPageVO;

import java.util.List;

/**
 * AI历史记录服务接口。
 *
 * @author ruoyi
 */
public interface IAiHistoryService {

    AiHistoryPageVO queryHistory(AiHistoryQueryDTO queryDTO, Long userId);

    List<AiHistoryItemVO> queryRecentList(Long userId, Integer limit);
}
