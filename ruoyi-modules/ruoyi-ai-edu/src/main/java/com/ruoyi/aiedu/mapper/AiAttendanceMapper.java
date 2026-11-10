package com.ruoyi.aiedu.mapper;

import com.ruoyi.aiedu.domain.AttendanceStatus;
import com.ruoyi.aiedu.domain.AiAttendance;
import com.ruoyi.aiedu.domain.vo.AiAttendanceVO;

import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AiAttendanceMapper {
    AiAttendanceVO selectAttendanceById(Long attendanceId);

    AiAttendance selectBySessionAndStudent(@Param("sessionId") Long sessionId, @Param("studentUserId") Long studentUserId);

    /**
     * 批量查询会话下指定学生的出勤记录。
     *
     * @param sessionId  会话ID
     * @param studentIds 学生用户ID列表
     * @return 出勤记录列表
     */
    List<AiAttendance> selectBySessionAndStudents(@Param("sessionId") Long sessionId,
                                                  @Param("studentIds") List<Long> studentIds);

    List<AiAttendanceVO> selectAttendanceList(AiAttendance attendance);

    List<AiAttendanceVO> selectAttendanceBySession(Long sessionId);

    int insertAttendance(AiAttendance attendance);

    /**
     * 批量插入出勤记录（一次多值 INSERT）。
     *
     * @param list 出勤记录列表
     * @return 影响行数
     */
    int insertAttendanceBatch(@Param("list") List<AiAttendance> list);

    int updateAttendance(AiAttendance attendance);

    int deleteAttendanceById(Long attendanceId);

    /**
     * 删除某节课的全部考勤记录（取消课时）。
     */
    int deleteBySessionId(@Param("sessionId") Long sessionId);

    int countBySessionAndStatus(@Param("sessionId") Long sessionId, @Param("status") AttendanceStatus status);
}
