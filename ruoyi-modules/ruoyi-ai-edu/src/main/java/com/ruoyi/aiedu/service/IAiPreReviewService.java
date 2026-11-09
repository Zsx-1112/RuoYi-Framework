package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.AiAssignment;

/**
 * 作业预批 AI 评分服务。
 *
 * <p>复用 {@link IAiModelClient} 调大模型，对学生提交的作答打分（0-100）+ 文字评语。
 * 设计为异步、容错：失败不影响提交本身，只是没有 ai_score。
 *
 * @author ruoyi
 */
public interface IAiPreReviewService {
    /**
     * 异步对一次提交做 AI 预批，结果写回 submission.ai_score / ai_comment。
     * 失败时静默记日志，不抛异常。
     */
    void preReviewAsync(Long submissionId);
}
