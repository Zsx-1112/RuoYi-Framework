package com.ruoyi.aiedu.service.impl;

import com.ruoyi.aiedu.domain.AiSemester;
import com.ruoyi.aiedu.exception.AiEduErrorCode;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.aiedu.mapper.AiSemesterMapper;
import com.ruoyi.aiedu.service.IAiSemesterService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AiSemesterServiceImpl implements IAiSemesterService {

    private final AiSemesterMapper semesterMapper;

    public AiSemesterServiceImpl(AiSemesterMapper semesterMapper) {
        this.semesterMapper = semesterMapper;
    }

    @Override
    public AiSemester selectSemesterById(Long semesterId) {
        return semesterMapper.selectSemesterById(semesterId);
    }

    @Override
    public List<AiSemester> selectSemesterList(AiSemester semester) {
        return semesterMapper.selectSemesterList(semester);
    }

    @Override
    public List<AiSemester> selectActiveSemesters() {
        return semesterMapper.selectActiveSemesters();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertSemester(AiSemester semester) {
        if (semesterMapper.countOverlapping(semester) > 0) {
            throw new ServiceException(AiEduErrorCode.SEMESTER_CONFLICT.getMessage());
        }
        return semesterMapper.insertSemester(semester);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateSemester(AiSemester semester) {
        if (semesterMapper.selectSemesterById(semester.getSemesterId()) == null) {
            throw new ServiceException(AiEduErrorCode.SEMESTER_NOT_FOUND.getMessage());
        }
        if (semesterMapper.countOverlapping(semester) > 0) {
            throw new ServiceException(AiEduErrorCode.SEMESTER_CONFLICT.getMessage());
        }
        return semesterMapper.updateSemester(semester);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteSemesterById(Long semesterId) {
        if (semesterMapper.selectSemesterById(semesterId) == null) {
            throw new ServiceException(AiEduErrorCode.SEMESTER_NOT_FOUND.getMessage());
        }
        return semesterMapper.deleteSemesterById(semesterId);
    }
}
