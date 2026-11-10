package com.ruoyi.aiedu.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 家长端聚合查询 Mapper。
 *
 * <p>只读查询，所有入参的 studentUserId 必须由 Service 层先校验家长关系。</p>
 *
 * @author ruoyi
 */
public interface AiParentPortalMapper {

    /**
     * 学生在各班的课时账户（总量/已用/剩余）。
     */
    List<Map<String, Object>> selectChildLessons(@Param("studentUserId") Long studentUserId);

    /**
     * 学生在指定日期区间内的课时（不含已取消）。
     */
    List<Map<String, Object>> selectSessionsBetween(@Param("studentUserId") Long studentUserId,
                                                    @Param("beginDate") String beginDate,
                                                    @Param("endDate") String endDate);

    /**
     * 学生最近若干条考勤记录。
     */
    List<Map<String, Object>> selectRecentAttendance(@Param("studentUserId") Long studentUserId,
                                                     @Param("limit") int limit);

    /**
     * 学生考勤状态汇总（每组一行：status / cnt）。
     */
    List<Map<String, Object>> selectAttendanceSummary(@Param("studentUserId") Long studentUserId);
}
