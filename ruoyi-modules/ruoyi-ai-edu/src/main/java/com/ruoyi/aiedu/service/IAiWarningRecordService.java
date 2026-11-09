package com.ruoyi.aiedu.service;

import java.util.List;

import com.ruoyi.aiedu.domain.vo.AiWarningDetailVO;
import com.ruoyi.aiedu.domain.vo.AiWarningOverviewVO;

/**
 * 预警记录服务。
 *
 * @author ruoyi
 */
public interface IAiWarningRecordService {

    List<AiWarningOverviewVO> overview(Long teacherUserId);

    List<AiWarningDetailVO> listRecords(Long teacherUserId, Long classId, String ruleType,
                                        String severity, String status);

    AiWarningDetailVO getDetail(Long teacherUserId, Long recordId);

    void handleRecord(Long teacherUserId, Long recordId, String handleNote);

    int countUnread(Long teacherUserId);
}
