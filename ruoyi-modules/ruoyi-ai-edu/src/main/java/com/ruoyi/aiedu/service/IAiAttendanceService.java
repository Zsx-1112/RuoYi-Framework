package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.AiAttendance;
import com.ruoyi.aiedu.domain.vo.AiAttendanceVO;
import com.ruoyi.aiedu.domain.vo.AiSessionAttendanceVO;

import java.util.List;

public interface IAiAttendanceService {
    AiSessionAttendanceVO selectSessionAttendance(Long sessionId, Long operatorUserId);

    List<AiAttendanceVO> selectAttendanceList(AiAttendance attendance);

    AiAttendanceVO checkin(Long sessionId, Long studentUserId, String source, Long operatorUserId);

    AiAttendanceVO checkinWithDeduct(Long sessionId, Long studentUserId, String source, Long operatorUserId);

    int batchManualAttendance(Long sessionId, Long classId, List<com.ruoyi.aiedu.domain.dto.AiAttendanceManualDTO.StudentAttendanceItem> items, Long operatorUserId);
}
