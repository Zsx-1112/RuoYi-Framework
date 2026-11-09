package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.AiParentStudent;

import java.util.List;

public interface IAiParentStudentService {
    List<AiParentStudent> selectByParent(Long parentUserId);

    List<AiParentStudent> selectByStudent(Long studentUserId);

    List<AiParentStudent> selectByClassId(Long classId);

    List<Long> selectParentIdsByStudent(Long studentUserId);

    int bindRelation(AiParentStudent record);

    int unbindRelation(Long id);
}
