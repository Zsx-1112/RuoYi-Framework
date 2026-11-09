package com.ruoyi.aiedu.service.impl;

import java.util.Date;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.ruoyi.aiedu.domain.AiAssignment;
import com.ruoyi.aiedu.domain.AiSubmission;
import com.ruoyi.aiedu.mapper.AiAssignmentMapper;
import com.ruoyi.aiedu.mapper.AiSubmissionMapper;
import com.ruoyi.aiedu.service.IAiModelClient;
import com.ruoyi.aiedu.service.IAiPreReviewService;
import com.ruoyi.common.core.utils.DateUtils;

/**
 * 作业 AI 预批实现。
 *
 * <p>异步执行：调 {@link IAiModelClient#complete(String, String, String)} 拿原始文本，
 * 用正则抽出 <code>SCORE: 0-100</code> + <code>COMMENT: ...</code> 写入 submission。
 * 异常不影响主流程，商用环境可替换为线程池隔离 + 重试。
 *
 * @author ruoyi
 */
@Service
public class AiPreReviewServiceImpl implements IAiPreReviewService {

    private static final Logger log = LoggerFactory.getLogger(AiPreReviewServiceImpl.class);

    /**
     * 匹配 "SCORE: 数字" 容忍中英文冒号和空格
     */
    private static final Pattern SCORE_PATTERN = Pattern.compile("SCORE\\s*[:：]\\s*(\\d{1,3})", Pattern.CASE_INSENSITIVE);
    /**
     * 匹配 "COMMENT: ..." 多行
     */
    private static final Pattern COMMENT_PATTERN = Pattern.compile("COMMENT\\s*[:：]\\s*(.+)", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private static final String SYSTEM_PROMPT = "你是一位严谨的教师，擅长根据学生所在学段对学生作业进行客观评分。";

    @Autowired
    private IAiModelClient aiModelClient;

    @Autowired
    private AiSubmissionMapper aiSubmissionMapper;

    @Autowired
    private AiAssignmentMapper aiAssignmentMapper;

    @Autowired
    @Qualifier("aiEduAsyncExecutor")
    private Executor executor;

    /**
     * 异步执行 AI 预批改。
     *
     * @param submissionId 提交ID
     */
    @Override
    public void preReviewAsync(final Long submissionId) {
        try {
            executor.execute(() -> {
                try {
                    doPreReview(submissionId);
                } catch (Exception e) {
                    log.error("[AiPreReview] submission={} pre-review failed", submissionId, e);
                }
            });
        } catch (RejectedExecutionException e) {
            // 预批是尽力而为的能力，队列满时直接放弃，不能阻塞提交入口
            log.warn("[AiPreReview] AI异步队列已满，跳过预批改 submission={}", submissionId);
        }
    }

    /**
     * 执行 AI 预批改核心逻辑（调用 AI 模型解析分数和评语）。
     */
    private void doPreReview(Long submissionId) {
        AiSubmission submission = aiSubmissionMapper.selectBySubmissionId(submissionId);
        if (submission == null) {
            log.warn("[AiPreReview] submission not found, id={}", submissionId);
            return;
        }
        if (submission.getReviewStatus() != null && submission.getReviewStatus() == 2) {
            // 已经被教师批改过，不再覆盖
            return;
        }
        String answer = submission.getAnswerContent();
        if (answer == null || answer.trim().isEmpty()) {
            return;
        }
        AiAssignment assignment = aiAssignmentMapper.selectByAssignmentId(submission.getAssignmentId());
        String sourceType = assignment == null ? "GENERIC" : assignment.getSourceType();
        String userPrompt = buildPrompt(sourceType, assignment == null ? null : assignment.getTitle(), answer);
        // AI 不可用时直接跳过：此前传入 "SCORE: 60\nCOMMENT: 作答已收到…" 作为降级文案，
        // 该文案会被正则解析并当作真实 AI 预批改写入 submission，教师无法分辨真伪。
        if (!aiModelClient.isAvailable()) {
            log.info("[AiPreReview] AI 不可用，跳过预批改 submission={}", submissionId);
            return;
        }
        String raw = aiModelClient.complete(SYSTEM_PROMPT, userPrompt, "");

        Integer score = extractScore(raw);
        String comment = extractComment(raw);
        if (score == null) {
            log.warn("[AiPreReview] no score parsed from raw text for submission={}", submissionId);
            return;
        }
        Date now = DateUtils.getNowDate();
        int updated = aiSubmissionMapper.updateAiPreReviewResult(submissionId, score, comment, now);
        if (updated == 0) {
            log.info("[AiPreReview] submission={} skipped because teacher review already completed", submissionId);
            return;
        }
        log.info("[AiPreReview] submission={} scored={}", submissionId, score);
    }

    /**
     * 构建 AI 批改 prompt。
     */
    private String buildPrompt(String sourceType, String title, String answer) {
        StringBuilder sb = new StringBuilder();
        sb.append("【作业来源】").append(sourceType).append('\n');
        if (title != null) {
            sb.append("【作业标题】").append(title).append('\n');
        }
        // 截断避免超长 prompt
        String snippet = answer.length() > 2000 ? answer.substring(0, 2000) : answer;
        sb.append("【学生作答】\n").append(snippet).append("\n\n");
        sb.append("请按以下格式输出：\n");
        sb.append("SCORE: <0-100 之间的整数>\n");
        sb.append("COMMENT: <100 字以内评语，客观指出优缺点>\n");
        return sb.toString();
    }

    /**
     * 从 AI 返回文本中提取分数。
     */
    private Integer extractScore(String raw) {
        if (raw == null) {
            return null;
        }
        Matcher m = SCORE_PATTERN.matcher(raw);
        if (!m.find()) {
            return null;
        }
        int s = Integer.parseInt(m.group(1));
        if (s < 0) {
            s = 0;
        }
        if (s > 100) {
            s = 100;
        }
        return s;
    }

    /**
     * 从 AI 返回文本中提取评语。
     */
    private String extractComment(String raw) {
        if (raw == null) {
            return null;
        }
        Matcher m = COMMENT_PATTERN.matcher(raw);
        if (!m.find()) {
            return null;
        }
        return m.group(1).trim();
    }
}
