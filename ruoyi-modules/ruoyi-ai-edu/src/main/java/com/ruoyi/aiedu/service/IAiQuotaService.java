package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.AiUserQuotaSnapshot;

/**
 * AI额度快照服务。
 *
 * @author ruoyi
 */
public interface IAiQuotaService {
    AiUserQuotaSnapshot getQuotaSnapshot(Long userId, String quotaType);

    AiUserQuotaSnapshot assertQuotaAvailable(Long userId, String quotaType, String message);

    AiUserQuotaSnapshot consumeQuota(Long userId, String quotaType, String operator);

    AiUserQuotaSnapshot syncQuotaSnapshot(Long userId, String quotaType, Integer quotaTotal, String operator);
}
