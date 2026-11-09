
package com.ruoyi.workflow.service.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.workflow.mapper.WfTaskMapper;

/**
 * WfAssigneeResolver 审批人解析单元测试
 *
 * @author ruoyi
 * @since 2026-05-26
 */
@ExtendWith(MockitoExtension.class)
class WfAssigneeResolverTest {

    @Mock
    private WfTaskMapper wfTaskMapper;

    @InjectMocks
    private WfAssigneeResolver resolver;

    @Test
    void testResolveUsesVariableApproversBeforeGraphDefaults() {
        when(wfTaskMapper.selectNodeAssigneeUserIds(10L, "approve", 200L)).thenReturn(List.of(300L, 301L));

        List<Long> result = resolver.resolveAssigneeUserIds(
                10L,
                200L,
                "{\"wfNodeApprovers\":{\"approve\":[300]}}",
                "approve",
                999L,
                List.of(998L, 997L));

        assertThat(result).containsExactly(300L);
    }

    @Test
    void testResolveRejectsApproverOutsideConfiguredCandidates() {
        when(wfTaskMapper.selectNodeAssigneeUserIds(10L, "approve", 200L)).thenReturn(List.of(300L, 301L));

        assertThatThrownBy(() -> resolver.resolveAssigneeUserIds(
                10L,
                200L,
                "{\"wfNodeApprovers\":{\"approve\":[999]}}",
                "approve",
                null,
                List.of()))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("Approver user 999 is not in configured candidates for node approve");
    }
}

