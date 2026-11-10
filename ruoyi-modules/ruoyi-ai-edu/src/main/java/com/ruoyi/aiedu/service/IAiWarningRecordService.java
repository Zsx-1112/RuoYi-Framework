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

    /**
     * 标记已处理：从「未读/已读」流转到 HANDLED。
     */
    void handleRecord(Long teacherUserId, Long recordId, String handleNote);

    /**
     * 标记为误报/忽略：从「未读/已读」流转到 IGNORED。
     */
    void ignoreRecord(Long teacherUserId, Long recordId, String handleNote);

    /**
     * 标记单条预警为已读。
     */
    void markRead(Long teacherUserId, Long recordId);

    /**
     * 批量标记已读，可限定班级。
     *
     * @return 更新条数
     */
    int markAllRead(Long teacherUserId, Long classId);

    int countUnread(Long teacherUserId);
}
