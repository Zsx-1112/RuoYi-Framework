package com.ruoyi.aiedu.mapper;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.aiedu.domain.AiAssignment;

/**
 * 班级作业 Mapper。
 *
 * @author ruoyi
 */
public interface AiAssignmentMapper {
    AiAssignment selectByAssignmentId(@Param("assignmentId") Long assignmentId);

    List<AiAssignment> selectByClassId(@Param("classId") Long classId);

    /**
     * 批量查询多个班级的作业列表（用于消除学情统计的 N+1）。
     *
     * @param classIds 班级ID列表
     * @return 作业列表
     */
    List<AiAssignment> selectByClassIds(@Param("classIds") List<Long> classIds);

    List<AiAssignment> selectByTeacherUserId(@Param("teacherUserId") Long teacherUserId);

    List<AiAssignment> selectActiveByStudentUserId(@Param("studentUserId") Long studentUserId);

    /**
     * 学生全量作业（按发布倒序）
     */
    List<AiAssignment> selectAllByStudentUserId(@Param("studentUserId") Long studentUserId);

    int insertAiAssignment(AiAssignment assignment);

    int updateStatus(@Param("assignmentId") Long assignmentId, @Param("status") Integer status,
                     @Param("updateBy") String updateBy, @Param("updateTime") Date updateTime);

    int updateAssignment(@Param("assignmentId") Long assignmentId, @Param("title") String title,
                         @Param("description") String description, @Param("deadline") Date deadline,
                         @Param("updateBy") String updateBy, @Param("updateTime") Date updateTime);

    int countByClassId(@Param("classId") Long classId);

    /**
     * 批量统计多个班级的作业数（用于消除班级列表页的 N+1）。
     *
     * @param classIds 班级ID列表
     * @return 每行包含 classId、assignmentCount
     */
    List<Map<String, Object>> countByClassIds(@Param("classIds") List<Long> classIds);
}
