package com.ruoyi.system.service.impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.mapper.SysDashboardMapper;
import com.ruoyi.system.service.ISysDashboardService;

/**
 * Dashboard data from DB + Redis.
 */
@Service
public class SysDashboardServiceImpl implements ISysDashboardService {
    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    @Autowired
    private SysDashboardMapper dashboardMapper;

    @Autowired
    private RedisService redisService;

    @Override
    public Map<String, Object> getSummary(int trendDays) {
        if (trendDays < 7) {
            trendDays = 7;
        }
        if (trendDays > 30) {
            trendDays = 30;
        }
        int daySpan = trendDays - 1;

        Map<String, Object> out = new HashMap<>();
        Long userTotal = nz(dashboardMapper.countValidUsers());
        Long loginToday = nz(dashboardMapper.countLoginSuccessToday());
        Long operToday = nz(dashboardMapper.countOperLogToday());
        Long failedToday = nz(dashboardMapper.countOperLogFailedToday());

        Collection<String> tokenKeys = redisService.keys(CacheConstants.LOGIN_TOKEN_KEY + "*");
        int onlineCount = tokenKeys != null ? tokenKeys.size() : 0;

        out.put("userTotal", userTotal);
        out.put("loginToday", loginToday);
        out.put("operlogToday", operToday);
        out.put("operlogFailedToday", failedToday);
        out.put("onlineCount", onlineCount);

        List<Map<String, Object>> rawTrend = dashboardMapper.selectLoginCountByDay(daySpan);
        Map<String, Long> byDay = new HashMap<>();
        if (rawTrend != null) {
            for (Map<String, Object> row : rawTrend) {
                Object d = row.get("statDate");
                Object c = row.get("cnt");
                if (d != null && c != null) {
                    byDay.put(String.valueOf(d), Long.parseLong(String.valueOf(c)));
                }
            }
        }
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(daySpan);
        List<String> categories = new ArrayList<>();
        List<Long> series = new ArrayList<>();
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            String key = d.format(DAY_FMT);
            categories.add(key.substring(5));
            series.add(byDay.getOrDefault(key, 0L));
        }
        out.put("loginTrendCategories", categories);
        out.put("loginTrendSeries", series);

        out.put("operModuleStats", dashboardMapper.selectOperLogGroupByTitle(8));
        out.put("recentOperLogs", dashboardMapper.selectRecentOperLogs(8));

        return out;
    }

    private static long nz(Long v) {
        return v == null ? 0L : v;
    }
}
