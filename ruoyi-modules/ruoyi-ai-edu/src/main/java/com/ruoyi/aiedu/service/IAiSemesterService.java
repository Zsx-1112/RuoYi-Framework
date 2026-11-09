package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.AiSemester;

import java.util.List;

public interface IAiSemesterService {
    AiSemester selectSemesterById(Long semesterId);

    List<AiSemester> selectSemesterList(AiSemester semester);

    List<AiSemester> selectActiveSemesters();

    int insertSemester(AiSemester semester);

    int updateSemester(AiSemester semester);

    int deleteSemesterById(Long semesterId);
}
