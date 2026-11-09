package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.aiedu.domain.AiAssignment;
import com.ruoyi.aiedu.domain.AiSubmission;
import com.ruoyi.aiedu.mapper.AiAssignmentMapper;
import com.ruoyi.aiedu.mapper.AiSubmissionMapper;
import com.ruoyi.aiedu.service.IAiModelClient;

@ExtendWith(MockitoExtension.class)
class AiPreReviewServiceImplTest {

    @Mock
    private IAiModelClient aiModelClient;

    @Mock
    private AiSubmissionMapper aiSubmissionMapper;

    @Mock
    private AiAssignmentMapper aiAssignmentMapper;

    @Mock
    private Executor executor;

    @InjectMocks
    private AiPreReviewServiceImpl service;

    @Test
    void preReviewPersistsAiFieldsThroughDedicatedAtomicUpdate() {
        AiSubmission submission = new AiSubmission();
        submission.setSubmissionId(11L);
        submission.setAssignmentId(21L);
        submission.setAnswerContent("answer");
        submission.setReviewStatus(1);
        when(aiSubmissionMapper.selectBySubmissionId(11L)).thenReturn(submission);
        AiAssignment assignment = new AiAssignment();
        assignment.setTitle("title");
        assignment.setSourceType("QUESTION");
        when(aiAssignmentMapper.selectByAssignmentId(21L)).thenReturn(assignment);
        when(aiModelClient.isAvailable()).thenReturn(true);
        when(aiModelClient.complete(any(), any(), any())).thenReturn("SCORE: 88\nCOMMENT: good");
        runInline();

        service.preReviewAsync(11L);

        assertThat(org.mockito.Mockito.mockingDetails(aiSubmissionMapper).getInvocations())
                .anyMatch(invocation -> invocation.getMethod().getName().equals("updateAiPreReviewResult"));
        assertThat(org.mockito.Mockito.mockingDetails(aiSubmissionMapper).getInvocations())
                .noneMatch(invocation -> invocation.getMethod().getName().equals("updateAiSubmission"));
    }

    /**
     * AI 不可用时不得把降级文案当真实预批改落库（此前会写入 "SCORE: 60"）。
     */
    @Test
    void unavailableAiMustNotPersistFabricatedScore() {
        AiSubmission submission = new AiSubmission();
        submission.setSubmissionId(12L);
        submission.setAssignmentId(22L);
        submission.setAnswerContent("answer");
        submission.setReviewStatus(1);
        when(aiSubmissionMapper.selectBySubmissionId(12L)).thenReturn(submission);
        AiAssignment assignment = new AiAssignment();
        assignment.setTitle("title");
        assignment.setSourceType("QUESTION");
        when(aiAssignmentMapper.selectByAssignmentId(22L)).thenReturn(assignment);
        when(aiModelClient.isAvailable()).thenReturn(false);
        runInline();

        service.preReviewAsync(12L);

        verify(aiSubmissionMapper, never()).updateAiPreReviewResult(any(), any(), any(), any());
        verify(aiModelClient, never()).complete(any(), any(), any());
    }

    /**
     * 队列满时直接放弃异步预批改，不能把异常抛给提交入口。
     */
    @Test
    void rejectedExecutionIsSwallowed() {
        doAnswer(invocation -> {
            throw new RejectedExecutionException("queue full");
        }).when(executor).execute(any(Runnable.class));

        service.preReviewAsync(13L);

        verify(aiSubmissionMapper, never()).selectBySubmissionId(any());
    }

    private void runInline() {
        doAnswer(invocation -> {
            ((Runnable) invocation.getArgument(0)).run();
            return null;
        }).when(executor).execute(any(Runnable.class));
    }
}
