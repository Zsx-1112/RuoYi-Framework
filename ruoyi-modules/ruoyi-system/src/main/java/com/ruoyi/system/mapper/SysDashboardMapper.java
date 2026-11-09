package com.ruoyi.system.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

/**
 * Dashboard statistics mapper.
 */
public interface SysDashboardMapper {
    Long countValidUsers();

    Long countLoginSuccessToday();

    Long countOperLogToday();

    /**
     * oper_log failed count today (status = 1)
     */
    Long countOperLogFailedToday();

    /**
     * daySpan: e.g. 6 for last 7 days including today
     */
    List<Map<String, Object>> selectLoginCountByDay(@Param("daySpan") int daySpan);

    List<Map<String, Object>> selectOperLogGroupByTitle(@Param("limit") int limit);

    List<Map<String, Object>> selectRecentOperLogs(@Param("limit") int limit);
}
