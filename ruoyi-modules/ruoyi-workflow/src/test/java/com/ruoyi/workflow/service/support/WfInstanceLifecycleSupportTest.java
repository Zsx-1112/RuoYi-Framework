
package com.ruoyi.workflow.service.support;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.ruoyi.workflow.callback.WfInstanceTerminalPublisher;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfInstance;
import com.ruoyi.workflow.mapper.WfInstanceMapper;
import com.ruoyi.workflow.mapper.WfTaskMapper;
import com.ruoyi.workflow.service.IWfCcService;

/**
 * WfInstanceLifecycleSupport 实例生命周期协作类单元测试
 *
 * @author ruoyi
 * @since 2026-05-26
 */
@ExtendWith(MockitoExtension.class)
class WfInstanceLifecycleSupportTest {

    @Mock
    private WfInstanceMapper wfInstanceMapper;
    @Mock
    private WfTaskMapper wfTaskMapper;
    @Mock
    private IWfCcService wfCcService;
    @Mock
    private WfInstanceTerminalPublisher terminalPublisher;

    @InjectMocks
    private WfInstanceLifecycleSupport support;

    @Test
    void testArchiveTerminalInstanceCopiesHistoryAndClearsRuntimeData() {
        WfInstance instance = new WfInstance();
        instance.setInstanceId(601L);
        instance.setStatus(WfConstants.INSTANCE_APPROVED);

        support.archiveAndClearTerminalInstance(instance);

        verify(wfInstanceMapper).insertHistoricByInstanceId(601L);
        verify(wfTaskMapper).insertHistoricByInstanceId(601L);
        verify(wfTaskMapper).deleteByInstanceId(601L);
        verify(wfInstanceMapper).deleteWfInstanceById(601L);
        verify(terminalPublisher).publishTerminal(instance);
    }

    @Test
    void testCreateEndCcRecordsUsesEmptyListWhenNoConfig() {
        support.createEndCcRecords(601L, "{}", new Date());
        verify(wfCcService).createCcRecords(eq(601L), eq(null), eq(List.of()), any());
    }
}

