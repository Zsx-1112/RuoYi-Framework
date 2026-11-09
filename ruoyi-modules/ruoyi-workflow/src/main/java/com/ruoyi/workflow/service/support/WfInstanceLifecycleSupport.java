
package com.ruoyi.workflow.service.support;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Component;
import com.ruoyi.workflow.callback.WfInstanceTerminalPublisher;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfInstance;
import com.ruoyi.workflow.mapper.WfInstanceMapper;
import com.ruoyi.workflow.mapper.WfTaskMapper;
import com.ruoyi.workflow.service.IWfCcService;
import com.ruoyi.workflow.utils.WfCcUtils;

/**
 * 流程实例生命周期协作类
 *
 * @author ruoyi
 * @since 2026-05-26
 */
@Component
public class WfInstanceLifecycleSupport {

    private final WfInstanceMapper wfInstanceMapper;
    private final WfTaskMapper wfTaskMapper;
    private final IWfCcService wfCcService;
    private final WfInstanceTerminalPublisher terminalPublisher;

    public WfInstanceLifecycleSupport(WfInstanceMapper wfInstanceMapper, WfTaskMapper wfTaskMapper,
                                      IWfCcService wfCcService, WfInstanceTerminalPublisher terminalPublisher) {
        this.wfInstanceMapper = wfInstanceMapper;
        this.wfTaskMapper = wfTaskMapper;
        this.wfCcService = wfCcService;
        this.terminalPublisher = terminalPublisher;
    }

    public void createNodeCcRecords(Long instanceId, String nodeId, String variablesJson, Date now) {
        List<Long> ccUserIds = WfCcUtils.extractNodeCcUserIds(variablesJson, nodeId);
        wfCcService.createCcRecords(instanceId, nodeId, ccUserIds, now);
    }

    public void createEndCcRecords(Long instanceId, String variablesJson, Date now) {
        List<Long> ccUserIds = WfCcUtils.extractEndCcUserIds(variablesJson);
        wfCcService.createCcRecords(instanceId, null, ccUserIds, now);
    }

    public void archiveAndClearTerminalInstance(WfInstance instance) {
        if (instance == null || instance.getInstanceId() == null) {
            return;
        }
        if (WfConstants.INSTANCE_RUNNING.equals(instance.getStatus())) {
            return;
        }
        wfInstanceMapper.insertHistoricByInstanceId(instance.getInstanceId());
        wfTaskMapper.insertHistoricByInstanceId(instance.getInstanceId());
        wfTaskMapper.deleteByInstanceId(instance.getInstanceId());
        wfInstanceMapper.deleteWfInstanceById(instance.getInstanceId());
        terminalPublisher.publishTerminal(instance);
    }

}

