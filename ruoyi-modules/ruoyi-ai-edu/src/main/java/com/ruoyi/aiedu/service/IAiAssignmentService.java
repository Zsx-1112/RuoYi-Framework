package com.ruoyi.aiedu.service;

import java.util.List;

import com.ruoyi.aiedu.domain.dto.AiAssignmentPublishDTO;
import com.ruoyi.aiedu.domain.dto.AiAssignmentUpdateDTO;
import com.ruoyi.aiedu.domain.dto.AiSubmissionRejectDTO;
import com.ruoyi.aiedu.domain.dto.AiSubmissionReviewDTO;
import com.ruoyi.aiedu.domain.dto.AiSubmissionSubmitDTO;
import com.ruoyi.aiedu.domain.vo.AiAssignmentVO;
import com.ruoyi.aiedu.domain.vo.AiSubmissionVO;

/**
 * 作业布置与提交服务。
 *
 * @author ruoyi
 */
public interface IAiAssignmentService {
    // ---- 教师侧 ----

    /**
     * 教师布置作业。
     */
    AiAssignmentVO publish(Long teacherUserId, String username, AiAssignmentPublishDTO dto);

    /**
     * 教师我的作业列表（按班级筛选，可选）。
     */
    List<AiAssignmentVO> teacherAssignments(Long teacherUserId, Long classId);

    /**
     * 作业详情（教师）。
     */
    AiAssignmentVO assignmentDetail(Long teacherUserId, Long assignmentId);

    /**
     * 作业详情（学生）：需为该班在班成员，返回来源内容供作答。
     */
    AiAssignmentVO studentAssignmentDetail(Long studentUserId, Long assignmentId);

    /**
     * 教师撤回作业（软删）。
     */
    int withdraw(Long teacherUserId, String username, Long assignmentId);

    /**
     * 教师更新作业信息（截止时间、标题、描述等）。
     */
    AiAssignmentVO updateAssignment(Long teacherUserId, String username, AiAssignmentUpdateDTO dto);

    /**
     * 教师查看某次作业的批改看板：包含未提交学生（submissionId 为 null）。
     */
    List<AiSubmissionVO> assignmentSubmissions(Long teacherUserId, Long assignmentId);

    /**
     * 教师批改提交。
     */
    AiSubmissionVO review(Long teacherUserId, String username, AiSubmissionReviewDTO dto);

    /**
     * 教师打回提交，学生可修改后重新提交。
     */
    AiSubmissionVO reject(Long teacherUserId, String username, AiSubmissionRejectDTO dto);

    // ---- 学生侧 ----

    /**
     * 学生作业列表（进行中）。
     */
    List<AiAssignmentVO> studentActiveAssignments(Long studentUserId);

    /**
     * 学生作业全量列表（按状态聚合：待办/已提交/已批改/已过期）。
     * 客户端通过 {@code AiAssignmentVO.submissionStatus / reviewStatus / status} 自行判断。
     */
    List<AiAssignmentVO> studentAllAssignments(Long studentUserId);

    /**
     * 学生提交作业。
     */
    AiSubmissionVO submit(Long studentUserId, String username, AiSubmissionSubmitDTO dto);

    /**
     * 学生查看自己的提交。
     */
    AiSubmissionVO mySubmission(Long studentUserId, Long assignmentId);

    /**
     * 关闭所有已过截止时间的作业（定时任务调用）。
     *
     * @return 被关闭的作业数
     */
    int closeExpiredAssignments();
}
