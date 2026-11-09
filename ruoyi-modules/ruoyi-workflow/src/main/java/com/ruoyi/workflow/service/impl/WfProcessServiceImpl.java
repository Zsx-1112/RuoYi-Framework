package com.ruoyi.workflow.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.workflow.domain.WfDefinition;
import com.ruoyi.workflow.domain.WfInstance;
import com.ruoyi.workflow.domain.WfTask;
import com.ruoyi.workflow.domain.dto.WfAddSignTaskDTO;
import com.ruoyi.workflow.domain.dto.WfCompleteTaskDTO;
import com.ruoyi.workflow.domain.dto.WfReturnNodeDTO;
import com.ruoyi.workflow.domain.dto.WfReturnTaskDTO;
import com.ruoyi.workflow.domain.dto.WfTransferTaskDTO;
import com.ruoyi.workflow.mapper.WfDefinitionMapper;
import com.ruoyi.workflow.mapper.WfInstanceMapper;
import com.ruoyi.workflow.mapper.WfTaskMapper;
import com.ruoyi.workflow.service.IWfProcessService;
import com.ruoyi.workflow.service.engine.WfEngineRouter;
import com.ruoyi.workflow.service.engine.WfProcessEngine;

/**
 * Process service facade: routes to LINEAR or BPMN engine by definition / instance type.
 */
@Service
public class WfProcessServiceImpl implements IWfProcessService {

    @Autowired
    private WfDefinitionMapper wfDefinitionMapper;
    @Autowired
    private WfInstanceMapper wfInstanceMapper;
    @Autowired
    private WfTaskMapper wfTaskMapper;
    @Autowired
    private WfEngineRouter wfEngineRouter;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long startProcess(String defKey, String businessType, String businessKey, String title, String variablesJson,
                             Long startUserId, String createBy) {
        WfDefinition definition = wfDefinitionMapper.selectLatestEnabledByDefKey(defKey);
        if (definition == null) {
            throw new ServiceException("Process definition not found or disabled: " + defKey);
        }
        return wfEngineRouter.requireForDefinition(definition).startProcess(definition, businessType, businessKey, title,
                variablesJson, startUserId, createBy);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeTask(WfCompleteTaskDTO dto, Long userId, String username) {
        if (dto.getTaskId() == null) {
            throw new ServiceException("taskId is required");
        }
        WfTask task = wfTaskMapper.selectWfTaskById(dto.getTaskId());
        if (task == null) {
            // 任务可能已归档：按历史任务所属实例的引擎类型路由，不做硬编码 LINEAR 兜底
            WfTask hist = wfTaskMapper.selectHistoricWfTaskById(dto.getTaskId());
            if (hist != null) {
                WfInstance instance = wfInstanceMapper.selectWfInstanceById(hist.getInstanceId());
                if (instance != null) {
                    wfEngineRouter.requireForInstance(instance).completeTask(dto, userId, username);
                    return;
                }
            }
            throw new ServiceException("Task not found");
        }
        WfInstance instance = wfInstanceMapper.selectWfInstanceById(task.getInstanceId());
        wfEngineRouter.requireForInstance(instance).completeTask(dto, userId, username);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transferTask(WfTransferTaskDTO dto, Long userId, String username) {
        requireEngineForTask(dto.getTaskId()).transferTask(dto, userId, username);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnTask(WfReturnTaskDTO dto, Long userId, String username) {
        requireEngineForTask(dto.getTaskId()).returnTask(dto, userId, username);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSignTask(WfAddSignTaskDTO dto, Long userId, String username) {
        requireEngineForTask(dto.getTaskId()).addSignTask(dto, userId, username);
    }

    @Override
    public List<WfReturnNodeDTO> listReturnableNodes(Long taskId, Long userId) {
        return requireEngineForTask(taskId).listReturnableNodes(taskId, userId);
    }

    private WfProcessEngine requireEngineForTask(Long taskId) {
        if (taskId == null) {
            throw new ServiceException("taskId is required");
        }
        return wfEngineRouter.requireForTask(taskId);
    }
}
