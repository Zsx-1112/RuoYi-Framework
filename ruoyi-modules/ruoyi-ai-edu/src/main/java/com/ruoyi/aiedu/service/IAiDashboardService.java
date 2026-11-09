package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.vo.AiDashboardOverviewVO;

/**
 * AI首页概览服务。
 *
 * @author ruoyi
 */
public interface IAiDashboardService {
    AiDashboardOverviewVO overview(Long userId);
}
