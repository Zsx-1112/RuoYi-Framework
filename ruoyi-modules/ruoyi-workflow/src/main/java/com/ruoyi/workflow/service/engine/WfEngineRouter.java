package com.ruoyi.workflow.service.engine;

import java.util.List;

import org.springframework.stereotype.Component;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.workflow.domain.WfDefinition;
import com.ruoyi.workflow.domain.WfInstance;
import com.ruoyi.workflow.domain.WfTask;
import com.ruoyi.workflow.engine.WfEngineTypes;
import com.ruoyi.workflow.mapper.WfInstanceMapper;
import com.ruoyi.workflow.mapper.WfTaskMapper;

/**
 * Routes process operations to LINEAR or BPMN engine implementation.
 */
@Component
public class WfEngineRouter {

    private final List<WfProcessEngine> engines;
    private final WfInstanceMapper wfInstanceMapper;
    private final WfTaskMapper wfTaskMapper;

    public WfEngineRouter(List<WfProcessEngine> engines, WfInstanceMapper wfInstanceMapper,
                          WfTaskMapper wfTaskMapper) {
        this.engines = engines;
        this.wfInstanceMapper = wfInstanceMapper;
        this.wfTaskMapper = wfTaskMapper;
    }

    public WfProcessEngine requireForDefinition(WfDefinition definition) {
        if (definition == null) {
            throw new ServiceException("Process definition not found or disabled");
        }
        for (WfProcessEngine engine : engines) {
            if (engine.supportsDefinition(definition)) {
                return engine;
            }
        }
        throw new ServiceException("No process engine registered for type: "
                + WfEngineTypes.normalize(definition.getEngineType()));
    }

    public WfProcessEngine requireForInstance(WfInstance instance) {
        if (instance == null) {
            throw new ServiceException("Instance not found");
        }
        for (WfProcessEngine engine : engines) {
            if (engine.supportsInstance(instance)) {
                return engine;
            }
        }
        throw new ServiceException("No process engine registered for instance type: "
                + WfEngineTypes.normalize(instance.getEngineType()));
    }

    public WfProcessEngine requireForTask(Long taskId) {
        WfTask task = wfTaskMapper.selectWfTaskById(taskId);
        if (task == null) {
            throw new ServiceException("Task not found");
        }
        WfInstance instance = wfInstanceMapper.selectWfInstanceById(task.getInstanceId());
        return requireForInstance(instance);
    }
}
