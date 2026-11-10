package com.ruoyi.aiedu.mapper;

import com.ruoyi.aiedu.domain.AiSchedule;
import com.ruoyi.aiedu.domain.vo.AiScheduleVO;

import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AiScheduleMapper {
    AiScheduleVO selectScheduleById(Long scheduleId);

    /**
     * 批量查询排课视图（ES 同步等批量场景，替代逐条 selectScheduleById）。
     *
     * @param ids 排课ID列表（调用方需保证非空）
     * @return 排课视图列表
     */
    List<AiScheduleVO> selectScheduleByIds(@Param("ids") List<Long> ids);

    List<AiScheduleVO> selectScheduleList(AiSchedule schedule);

    List<AiScheduleVO> selectTimetableByClass(Long classId);

    List<AiScheduleVO> selectTimetableByTeacher(Long teacherUserId);

    int insertSchedule(AiSchedule schedule);

    /**
     * 批量插入排课（一次多值 INSERT，并回填 scheduleId）。
     *
     * <p>参数不加 @Param，以便 MyBatis 的 Jdbc3KeyGenerator 能把自增主键回填到列表中的每个元素。
     *
     * @param schedules 排课列表
     * @return 影响行数
     */
    int insertScheduleBatch(List<AiSchedule> schedules);

    int updateSchedule(AiSchedule schedule);

    int deleteScheduleById(Long scheduleId);

    long countTimeConflict(AiSchedule schedule);

    /**
     * 查询所有启用中的排课（供每日滚动生成课时）。
     */
    List<AiScheduleVO> selectAllActive();

    /**
     * 停用排课（保留历史课时关联，不做硬删除）。
     */
    int disableSchedule(@Param("scheduleId") Long scheduleId);

    /**
     * 班级解散时停用该班全部排课，避免滚动任务继续生成课时。
     */
    int disableByClassId(@Param("classId") Long classId, @Param("updateBy") String updateBy);
}
