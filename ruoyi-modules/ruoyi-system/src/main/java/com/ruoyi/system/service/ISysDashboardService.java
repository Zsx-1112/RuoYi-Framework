package com.ruoyi.system.service;

import java.util.Map;

/**
 * Home dashboard statistics.
 */
public interface ISysDashboardService {
    /**
     * Aggregated stats for dashboard charts and cards.
     *
     * @param trendDays 7 or 30 for login trend day span
     */
    Map<String, Object> getSummary(int trendDays);
}
