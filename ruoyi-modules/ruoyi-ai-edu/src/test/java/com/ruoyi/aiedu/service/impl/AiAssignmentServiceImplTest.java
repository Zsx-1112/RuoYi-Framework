package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.aiedu.domain.AiAssignment;
import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.AiSubmission;
import com.ruoyi.aiedu.domain.dto.AiAssignmentPublishDTO;
import com.ruoyi.aiedu.domain.dto.AiSubmissionRejectDTO;
import com.ruoyi.aiedu.domain.dto.AiSubmissionSubmitDTO;
import com.ruoyi.aiedu.domain.vo.AiAssignmentVO;
import com.ruoyi.aiedu.domain.vo.AiSubmissionVO;
import com.ruoyi.aiedu.mapper.AiAssignmentMapper;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiEssayRecordMapper;
import com.ruoyi.aiedu.mapper.AiLessonRecordMapper;
import com.ruoyi.aiedu.mapper.AiQuestionBankMapper;
import com.ruoyi.aiedu.mapper.AiQuestionRecordMapper;
import com.ruoyi.aiedu.mapper.AiSubmissionMapper;
import com.ruoyi.aiedu.service.IAiPreReviewService;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 作业闭环：自动截止、打回重做、未交名单与来源归属校验。
 */
@ExtendWith(MockitoExtension.class)
class AiAssignmentServiceImplTest {

    private static final Long ASSIGNMENT_ID = 11L;
    private static final Long CLASS_ID = 7L;
    private static final Long TEACHER_ID = 99L;
    private static final Long STUDENT_ID = 42L;
    private static final Long SUBMISSION_ID = 500L;

    @Mock
    private AiAssignmentMapper assignmentMapper;
    @Mock
    private AiClassMapper classMapper;
    @Mock
    private AiClassMemberMapper classMemberMapper;
    @Mock
    private AiSubmissionMapper submissionMapper;
    @Mock
    private IAiPreReviewService preReviewService;
    @Mock
    private AiQuestionRecordMapper questionRecordMapper;
    @Mock
    private AiLessonRecordMapper lessonRecordMapper;
    @Mock
    private AiEssayRecordMapper essayRecordMapper;
    @Mock
    private AiQuestionBankMapper questionBankMapper;

    @InjectMocks
    private AiAssignmentServiceImpl service;

    @Test
    void submitRejectedWhenAssignmentClosedAndNotReturned() {
        when(assignmentMapper.selectByAssignmentId(ASSIGNMENT_ID)).thenReturn(assignment(2, future()));
        when(submissionMapper.selectByAssignmentAndStudent(ASSIGNMENT_ID, STUDENT_ID)).thenReturn(null);

        assertThatThrownBy(() -> service.submit(STUDENT_ID, "stu", submitDTO()))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("不可提交");
        verify(submissionMapper, never()).insertAiSubmission(any());
    }

    @Test
    void submitAllowedForReturnedSubmissionEvenAfterDeadline() {
        AiAssignment closed = assignment(2, past());
        when(assignmentMapper.selectByAssignmentId(ASSIGNMENT_ID)).thenReturn(closed);
        when(submissionMapper.selectByAssignmentAndStudent(ASSIGNMENT_ID, STUDENT_ID))
                .thenReturn(submission(3));
        when(classMemberMapper.selectByClassAndStudent(CLASS_ID, STUDENT_ID)).thenReturn(activeMember());
        when(submissionMapper.updateForResubmit(eq(SUBMISSION_ID), eq("new answer"), any(), any(), eq("stu"), any()))
                .thenReturn(1);
        AiSubmission reread = submission(1);
        reread.setAnswerContent("new answer");
        when(submissionMapper.selectBySubmissionId(SUBMISSION_ID)).thenReturn(reread);

        AiSubmissionVO vo = service.submit(STUDENT_ID, "stu", submitDTO());

        assertThat(vo.getAnswerContent()).isEqualTo("new answer");
        assertThat(vo.getReviewStatus()).isEqualTo(1);
        verify(submissionMapper).updateForResubmit(eq(SUBMISSION_ID), eq("new answer"), any(), any(), eq("stu"), any());
    }

    @Test
    void submitRejectedWhenAlreadyReviewed() {
        when(assignmentMapper.selectByAssignmentId(ASSIGNMENT_ID)).thenReturn(assignment(1, future()));
        when(submissionMapper.selectByAssignmentAndStudent(ASSIGNMENT_ID, STUDENT_ID))
                .thenReturn(submission(2));
        when(classMemberMapper.selectByClassAndStudent(CLASS_ID, STUDENT_ID)).thenReturn(activeMember());

        assertThatThrownBy(() -> service.submit(STUDENT_ID, "stu", submitDTO()))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("已被批改");
        verify(submissionMapper, never()).updateForResubmit(anyLong(), any(), any(), any(), any(), any());
    }

    @Test
    void rejectRejectedForNonOwner() {
        when(submissionMapper.selectBySubmissionId(SUBMISSION_ID)).thenReturn(submission(1));
        when(assignmentMapper.selectByAssignmentId(ASSIGNMENT_ID)).thenReturn(assignment(1, future()));

        assertThatThrownBy(() -> service.reject(123L, "other", rejectDTO()))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("无权打回");
        verify(submissionMapper, never()).updateRejectResult(anyLong(), any(), any(), any());
    }

    @Test
    void rejectMarksSubmissionReturned() {
        AiSubmission returned = submission(3);
        returned.setTeacherComment("格式不对");
        when(submissionMapper.selectBySubmissionId(SUBMISSION_ID))
                .thenReturn(submission(1), returned);
        when(assignmentMapper.selectByAssignmentId(ASSIGNMENT_ID)).thenReturn(assignment(1, future()));
        when(submissionMapper.updateRejectResult(eq(SUBMISSION_ID), eq("格式不对"), eq("teacher"), any()))
                .thenReturn(1);

        AiSubmissionVO vo = service.reject(TEACHER_ID, "teacher", rejectDTO());

        assertThat(vo.getReviewStatus()).isEqualTo(3);
        assertThat(vo.getReviewStatusName()).isEqualTo("已打回");
        verify(submissionMapper).updateRejectResult(eq(SUBMISSION_ID), eq("格式不对"), eq("teacher"), any());
    }

    @Test
    void submissionsIncludeUnsubmittedStudents() {
        when(assignmentMapper.selectByAssignmentId(ASSIGNMENT_ID)).thenReturn(assignment(1, future()));
        AiSubmissionVO notSubmitted = new AiSubmissionVO();
        notSubmitted.setStudentUserId(STUDENT_ID);
        notSubmitted.setStudentNickname("小明");
        AiSubmissionVO submitted = new AiSubmissionVO();
        submitted.setStudentUserId(43L);
        submitted.setSubmissionId(SUBMISSION_ID);
        submitted.setReviewStatus(1);
        when(submissionMapper.selectBoard(ASSIGNMENT_ID, CLASS_ID)).thenReturn(List.of(notSubmitted, submitted));

        List<AiSubmissionVO> board = service.assignmentSubmissions(TEACHER_ID, ASSIGNMENT_ID);

        assertThat(board).hasSize(2);
        assertThat(board.get(0).getReviewStatus()).isZero();
        assertThat(board.get(0).getReviewStatusName()).isEqualTo("未提交");
        assertThat(board.get(1).getReviewStatusName()).isEqualTo("已提交");
    }

    @Test
    void closeExpiredAssignmentsDelegatesToMapper() {
        when(assignmentMapper.closeExpired(any())).thenReturn(3);

        assertThat(service.closeExpiredAssignments()).isEqualTo(3);
    }

    @Test
    void publishRejectsSourceNotOwnedByTeacher() {
        AiClass cls = new AiClass();
        cls.setClassId(CLASS_ID);
        cls.setTeacherUserId(TEACHER_ID);
        cls.setStatus(1);
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(cls);
        when(questionRecordMapper.selectAiQuestionRecordByIdAndUser(88L, TEACHER_ID)).thenReturn(null);

        AiAssignmentPublishDTO dto = new AiAssignmentPublishDTO();
        dto.setClassId(CLASS_ID);
        dto.setSourceType("QUESTION");
        dto.setSourceId(88L);
        dto.setTitle("作业");

        assertThatThrownBy(() -> service.publish(TEACHER_ID, "teacher", dto))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("不属于当前账号");
        verify(assignmentMapper, never()).insertAiAssignment(any());
    }

    @Test
    void studentDetailRejectsNonMember() {
        when(assignmentMapper.selectByAssignmentId(ASSIGNMENT_ID)).thenReturn(assignment(1, future()));
        when(classMemberMapper.selectByClassAndStudent(CLASS_ID, STUDENT_ID)).thenReturn(null);

        assertThatThrownBy(() -> service.studentAssignmentDetail(STUDENT_ID, ASSIGNMENT_ID))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("不在该班级");
    }

    // ---------- fixtures ----------

    private AiAssignment assignment(int status, Date deadline) {
        AiAssignment a = new AiAssignment();
        a.setAssignmentId(ASSIGNMENT_ID);
        a.setClassId(CLASS_ID);
        a.setTeacherUserId(TEACHER_ID);
        a.setSourceType("QUESTION");
        a.setSourceId(88L);
        a.setTitle("作业");
        a.setStatus(status);
        a.setDeadline(deadline);
        return a;
    }

    private AiSubmission submission(int reviewStatus) {
        AiSubmission s = new AiSubmission();
        s.setSubmissionId(SUBMISSION_ID);
        s.setAssignmentId(ASSIGNMENT_ID);
        s.setStudentUserId(STUDENT_ID);
        s.setReviewStatus(reviewStatus);
        s.setSubmitTime(new Date());
        return s;
    }

    private AiClassMember activeMember() {
        AiClassMember m = new AiClassMember();
        m.setClassId(CLASS_ID);
        m.setStudentUserId(STUDENT_ID);
        m.setStatus(1);
        return m;
    }

    private AiSubmissionSubmitDTO submitDTO() {
        AiSubmissionSubmitDTO dto = new AiSubmissionSubmitDTO();
        dto.setAssignmentId(ASSIGNMENT_ID);
        dto.setAnswerContent("new answer");
        return dto;
    }

    private AiSubmissionRejectDTO rejectDTO() {
        AiSubmissionRejectDTO dto = new AiSubmissionRejectDTO();
        dto.setSubmissionId(SUBMISSION_ID);
        dto.setReason(" 格式不对 ");
        return dto;
    }

    private Date future() {
        return new Date(System.currentTimeMillis() + 86_400_000L);
    }

    private Date past() {
        return new Date(System.currentTimeMillis() - 86_400_000L);
    }
}
