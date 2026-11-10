package com.ruoyi.aiedu.mapper;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.aiedu.domain.AiSubmission;
import com.ruoyi.aiedu.domain.vo.AiSubmissionVO;

/**
 * 作业提交 Mapper。
 *
 * @author ruoyi
 */
public interface AiSubmissionMapper {
    AiSubmission selectBySubmissionId(@Param("submissionId") Long submissionId);

    AiSubmission selectByAssignmentAndStudent(@Param("assignmentId") Long assignmentId,
                                              @Param("studentUserId") Long studentUserId);

    List<AiSubmission> selectByAssignmentId(@Param("assignmentId") Long assignmentId);

    /**
     * 教师批改看板：以班级在班学生为主表左连接提交记录。
     * <p>未提交学生的 {@code submissionId} 为 null，用于展示「未交名单」。</p>
     *
     * @param assignmentId 作业ID
     * @param classId      作业所属班级
     * @return 学生 + 提交记录
     */
    List<AiSubmissionVO> selectBoard(@Param("assignmentId") Long assignmentId, @Param("classId") Long classId);

    List<AiSubmission> selectByStudentUserId(@Param("studentUserId") Long studentUserId);

    int insertAiSubmission(AiSubmission submission);

    int updateAiSubmission(AiSubmission submission);

    int updateAiPreReviewResult(@Param("submissionId") Long submissionId,
                                @Param("aiScore") Integer aiScore,
                                @Param("aiComment") String aiComment,
                                @Param("updateTime") Date updateTime);

    int updateReviewResult(@Param("submissionId") Long submissionId, @Param("finalScore") Integer finalScore,
                           @Param("teacherComment") String teacherComment, @Param("reviewTime") Date reviewTime,
                           @Param("updateBy") String updateBy, @Param("updateTime") Date updateTime);

    /**
     * 打回重做：状态置 3，清空 AI/教师评分与批改时间，评语改为打回原因。
     *
     * @param submissionId     提交ID
     * @param teacherComment   打回原因
     * @param updateBy         操作人
     * @param updateTime       操作时间
     * @return 影响行数（0 表示当前状态不可打回）
     */
    int updateRejectResult(@Param("submissionId") Long submissionId,
                           @Param("teacherComment") String teacherComment,
                           @Param("updateBy") String updateBy,
                           @Param("updateTime") Date updateTime);

    /**
     * 重新提交：覆盖作答并清空上一轮的 AI/教师评分与评语，避免旧分数残留。
     *
     * @param submissionId  提交ID
     * @param answerContent 作答内容
     * @param attachUrl     附件链接
     * @param submitTime    提交时间
     * @param updateBy      操作人
     * @param updateTime    操作时间
     * @return 影响行数
     */
    int updateForResubmit(@Param("submissionId") Long submissionId,
                          @Param("answerContent") String answerContent,
                          @Param("attachUrl") String attachUrl,
                          @Param("submitTime") Date submitTime,
                          @Param("updateBy") String updateBy,
                          @Param("updateTime") Date updateTime);

    int countByAssignmentAndStatus(@Param("assignmentId") Long assignmentId,
                                   @Param("reviewStatus") Integer reviewStatus);

    /**
     * 批量统计多个作业的提交/批改数量（用于消除作业列表页的 N+1）。
     *
     * @param assignmentIds 作业ID列表
     * @return 每行包含 assignmentId、submittedCount、reviewedCount
     */
    List<Map<String, Object>> countByAssignmentIds(@Param("assignmentIds") List<Long> assignmentIds);

    Double averageFinalScoreByAssignment(@Param("assignmentId") Long assignmentId);

    Double averageFinalScoreByClass(@Param("classId") Long classId);

    List<Map<String, Object>> statByStudentInClass(@Param("classId") Long classId);

    int countByClassAndStatus(@Param("classId") Long classId, @Param("reviewStatus") Integer reviewStatus);

    List<Map<String, Object>> recent7DaysSubmissionByClass(@Param("classId") Long classId, @Param("now") Date now);

    // ========== V2.2.0 学情增强 ==========

    /**
     * 知识点掌握度统计
     */
    List<Map<String, Object>> statKnowledgeByClass(@Param("classId") Long classId);

    /**
     * 成绩分布统计
     */
    List<Map<String, Object>> statScoreDistributionByClass(@Param("classId") Long classId);

    /**
     * 长期趋势（日粒度：平均分+提交数）
     */
    List<Map<String, Object>> statTrendByClass(@Param("classId") Long classId,
                                               @Param("days") int days, @Param("now") Date now);

    // ========== 批量统计（用于消除班级学情统计的 N+1） ==========

    /**
     * 按班级批量统计提交/批改数量与平均分（一次查询覆盖多个班级）。
     *
     * @param classIds 班级ID列表
     * @return 每行包含 classId、submittedCount、reviewedCount、averageScore
     */
    List<Map<String, Object>> statClassOverviewByClassIds(@Param("classIds") List<Long> classIds);

    /**
     * 按班级批量统计每项作业的提交/批改数量与平均分。
     *
     * @param classIds 班级ID列表
     * @return 每行包含 assignmentId、classId、submittedCount、reviewedCount、averageScore
     */
    List<Map<String, Object>> statAssignmentOverviewByClassIds(@Param("classIds") List<Long> classIds);

    /**
     * 按班级批量统计每位学生的提交/批改数量与平均分。
     *
     * @param classIds 班级ID列表
     * @return 每行包含 classId、studentUserId、submittedCount、reviewedCount、averageScore
     */
    List<Map<String, Object>> statByStudentInClassIds(@Param("classIds") List<Long> classIds);

    /**
     * 按班级批量统计近 7 天每日提交数。
     *
     * @param classIds 班级ID列表
     * @param now      当前时间
     * @return 每行包含 classId、date、count
     */
    List<Map<String, Object>> recent7DaysSubmissionByClassIds(@Param("classIds") List<Long> classIds,
                                                              @Param("now") Date now);

    /**
     * 按班级批量统计知识点掌握度。
     *
     * @param classIds 班级ID列表
     * @return 每行包含 classId、knowledgePoint、correctRate、totalQuestions
     */
    List<Map<String, Object>> statKnowledgeByClassIds(@Param("classIds") List<Long> classIds);

    /**
     * 按班级批量统计成绩分布。
     *
     * @param classIds 班级ID列表
     * @return 每行包含 classId、range、count
     */
    List<Map<String, Object>> statScoreDistributionByClassIds(@Param("classIds") List<Long> classIds);

    /**
     * 按班级批量统计长期趋势（日粒度）。
     *
     * @param classIds 班级ID列表
     * @param days     统计天数
     * @param now      当前时间
     * @return 每行包含 classId、date、averageScore、submissionCount
     */
    List<Map<String, Object>> statTrendByClassIds(@Param("classIds") List<Long> classIds,
                                                  @Param("days") int days, @Param("now") Date now);
}
