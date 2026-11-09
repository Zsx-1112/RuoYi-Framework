package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;

import com.ruoyi.aiedu.domain.AiQuotaType;
import com.ruoyi.aiedu.domain.AiUserQuotaSnapshot;
import com.ruoyi.aiedu.mapper.AiUserQuotaSnapshotMapper;

/**
 * AiQuotaServiceImpl 配额快照获取测试
 */
@ExtendWith(MockitoExtension.class)
class AiQuotaServiceImplTest {

    @Mock
    private AiUserQuotaSnapshotMapper quotaSnapshotMapper;

    @InjectMocks
    private AiQuotaServiceImpl service;

    @Test
    void testGetQuotaSnapshotCreatesDefaultSnapshotWhenMissing() {
        Long userId = 1L;

        when(quotaSnapshotMapper.selectLatestByUserAndType(eq(userId), eq(AiQuotaType.QUESTION), any(Date.class)))
                .thenReturn(null);
        doAnswer(invocation -> {
            AiUserQuotaSnapshot snapshot = invocation.getArgument(0);
            snapshot.setSnapshotId(101L);
            return 1;
        }).when(quotaSnapshotMapper).insertAiUserQuotaSnapshot(any(AiUserQuotaSnapshot.class));

        AiUserQuotaSnapshot snapshot = service.getQuotaSnapshot(userId, AiQuotaType.QUESTION);

        assertThat(snapshot.getSnapshotId()).isEqualTo(101L);
        assertThat(snapshot.getUserId()).isEqualTo(userId);
        assertThat(snapshot.getQuotaType()).isEqualTo(AiQuotaType.QUESTION);
        assertThat(snapshot.getQuotaTotal()).isEqualTo(5);
        assertThat(snapshot.getUsedCount()).isEqualTo(0);
        assertThat(snapshot.getRemainCount()).isEqualTo(5);
        assertThat(snapshot.getQuotaPeriod()).isEqualTo("MONTHLY");
        verify(quotaSnapshotMapper).selectLatestByUserAndType(eq(userId), eq(AiQuotaType.QUESTION), any(Date.class));
        verify(quotaSnapshotMapper).insertAiUserQuotaSnapshot(any(AiUserQuotaSnapshot.class));
    }

    @Test
    void testGetQuotaSnapshotReturnsExistingSnapshotAfterDuplicateInsert() {
        Long userId = 1L;
        AiUserQuotaSnapshot existingSnapshot = buildSnapshot(100L, userId, AiQuotaType.QUESTION, 5, 0, 5);

        when(quotaSnapshotMapper.selectLatestByUserAndType(eq(userId), eq(AiQuotaType.QUESTION), any(Date.class)))
                .thenReturn(null)
                .thenReturn(existingSnapshot);
        when(quotaSnapshotMapper.insertAiUserQuotaSnapshot(any(AiUserQuotaSnapshot.class)))
                .thenThrow(new DuplicateKeyException("duplicate", new SQLIntegrityConstraintViolationException("duplicate")));

        AiUserQuotaSnapshot snapshot = service.getQuotaSnapshot(userId, AiQuotaType.QUESTION);

        assertThat(snapshot).isSameAs(existingSnapshot);
        assertThat(snapshot.getQuotaTotal()).isEqualTo(5);
        assertThat(snapshot.getRemainCount()).isEqualTo(5);
        verify(quotaSnapshotMapper, times(2)).selectLatestByUserAndType(eq(userId), eq(AiQuotaType.QUESTION), any(Date.class));
        verify(quotaSnapshotMapper).insertAiUserQuotaSnapshot(any(AiUserQuotaSnapshot.class));
    }

    @Test
    void testGetQuotaSnapshotReturnsExistingSnapshotWhenCauseIsSqlIntegrityViolation() {
        Long userId = 1L;
        AiUserQuotaSnapshot existingSnapshot = buildSnapshot(102L, userId, AiQuotaType.QUESTION, 5, 1, 4);
        DataIntegrityViolationException exception = new DataIntegrityViolationException("duplicate",
                new SQLIntegrityConstraintViolationException("Duplicate entry '1-question-MONTHLY' for key 'ai_edu_user_quota_snapshot.uk_user_quota_period'"));

        when(quotaSnapshotMapper.selectLatestByUserAndType(eq(userId), eq(AiQuotaType.QUESTION), any(Date.class)))
                .thenReturn(null)
                .thenReturn(existingSnapshot);
        when(quotaSnapshotMapper.insertAiUserQuotaSnapshot(any(AiUserQuotaSnapshot.class))).thenThrow(exception);

        AiUserQuotaSnapshot snapshot = service.getQuotaSnapshot(userId, AiQuotaType.QUESTION);

        assertThat(snapshot).isSameAs(existingSnapshot);
        assertThat(snapshot.getRemainCount()).isEqualTo(4);
        verify(quotaSnapshotMapper, times(2)).selectLatestByUserAndType(eq(userId), eq(AiQuotaType.QUESTION), any(Date.class));
        verify(quotaSnapshotMapper).insertAiUserQuotaSnapshot(any(AiUserQuotaSnapshot.class));
    }

    @Test
    void testGetQuotaSnapshotQueriesByCurrentTimeWhenStoredPeriodEndUsesNextMonthStart() {
        Long userId = 1L;
        AiUserQuotaSnapshot existingSnapshot = buildSnapshot(103L, userId, AiQuotaType.QUESTION, 5, 2, 3);

        when(quotaSnapshotMapper.selectLatestByUserAndType(eq(userId), eq(AiQuotaType.QUESTION), any(Date.class)))
                .thenReturn(existingSnapshot);

        AiUserQuotaSnapshot snapshot = service.getQuotaSnapshot(userId, AiQuotaType.QUESTION);

        assertThat(snapshot).isSameAs(existingSnapshot);
        assertThat(snapshot.getRemainCount()).isEqualTo(3);
        verify(quotaSnapshotMapper).selectLatestByUserAndType(eq(userId), eq(AiQuotaType.QUESTION), any(Date.class));
    }

    @Test
    void testListCurrentMonthSnapshotsQueriesByCurrentTime() {
        Long userId = 1L;
        List<AiUserQuotaSnapshot> snapshots = List.of(buildSnapshot(104L, userId, AiQuotaType.QUESTION, 5, 2, 3));

        when(quotaSnapshotMapper.selectLatestByUser(eq(userId), any(Date.class))).thenReturn(snapshots);

        List<AiUserQuotaSnapshot> result = service.listCurrentMonthSnapshots(userId);

        assertThat(result).isEqualTo(snapshots);
        verify(quotaSnapshotMapper).selectLatestByUser(eq(userId), any(Date.class));
    }

    @Test
    void testGetQuotaSnapshotThrowsWhenDuplicateInsertAndReloadMissing() {
        Long userId = 1L;
        DuplicateKeyException exception = new DuplicateKeyException("duplicate",
                new SQLIntegrityConstraintViolationException("duplicate"));

        when(quotaSnapshotMapper.selectLatestByUserAndType(eq(userId), eq(AiQuotaType.QUESTION), any(Date.class)))
                .thenReturn(null)
                .thenReturn(null);
        when(quotaSnapshotMapper.insertAiUserQuotaSnapshot(any(AiUserQuotaSnapshot.class))).thenThrow(exception);

        assertThatThrownBy(() -> service.getQuotaSnapshot(userId, AiQuotaType.QUESTION))
                .isSameAs(exception);
        verify(quotaSnapshotMapper, times(2)).selectLatestByUserAndType(eq(userId), eq(AiQuotaType.QUESTION), any(Date.class));
        verify(quotaSnapshotMapper).insertAiUserQuotaSnapshot(any(AiUserQuotaSnapshot.class));
    }

    private AiUserQuotaSnapshot buildSnapshot(Long snapshotId, Long userId, String quotaType, Integer quotaTotal,
                                              Integer usedCount, Integer remainCount) {
        AiUserQuotaSnapshot snapshot = new AiUserQuotaSnapshot();
        snapshot.setSnapshotId(snapshotId);
        snapshot.setUserId(userId);
        snapshot.setQuotaType(quotaType);
        snapshot.setQuotaTotal(quotaTotal);
        snapshot.setUsedCount(usedCount);
        snapshot.setRemainCount(remainCount);
        return snapshot;
    }
}
