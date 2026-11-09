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
}
