package com.ruoyi.aiedu.mapper;

import com.ruoyi.aiedu.domain.AiParentStudent;

import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AiParentStudentMapper {
    AiParentStudent selectById(@Param("id") Long id);

    AiParentStudent selectByParentAndStudent(@Param("parentUserId") Long parentUserId, @Param("studentUserId") Long studentUserId);

    List<AiParentStudent> selectByParent(Long parentUserId);

    List<AiParentStudent> selectByStudent(Long studentUserId);

    List<AiParentStudent> selectByClassId(Long classId);

    List<Long> selectParentIdsByStudent(Long studentUserId);

    int insertParentStudent(AiParentStudent record);

    int deleteParentStudent(Long id);

    /**
     * 校验用户是否存在（家长/学生绑定前置校验）。
     */
    int countSysUser(@Param("userId") Long userId);

    /**
     * 统计家长是否与某班级中的在班学生存在关联。
     */
    int countByParentAndClass(@Param("parentUserId") Long parentUserId,
                              @Param("classId") Long classId);
}
