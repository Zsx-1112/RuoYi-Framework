package com.ruoyi.workflow.service.engine;

import java.util.List;

import com.ruoyi.workflow.domain.WfDefinition;
import com.ruoyi.workflow.domain.WfInstance;
import com.ruoyi.workflow.domain.dto.WfAddSignTaskDTO;
import com.ruoyi.workflow.domain.dto.WfCompleteTaskDTO;
import com.ruoyi.workflow.domain.dto.WfReturnNodeDTO;
import com.ruoyi.workflow.domain.dto.WfReturnTaskDTO;
import com.ruoyi.workflow.domain.dto.WfTransferTaskDTO;

/**
 * Pluggable workflow process engine (LINEAR JSON graph or BPMN/Flowable).
 */
public interface WfProcessEngine {

    boolean supportsDefinition(WfDefinition definition);

    boolean supportsInstance(WfInstance instance);

    Long startProcess(WfDefinition definition, String businessType, String businessKey, String title,
                      String variablesJson, Long startUserId, String createBy);

    void completeTask(WfCompleteTaskDTO dto, Long userId, String username);

    void transferTask(WfTransferTaskDTO dto, Long userId, String username);

    void returnTask(WfReturnTaskDTO dto, Long userId, String username);

    void addSignTask(WfAddSignTaskDTO dto, Long userId, String username);

    /**
     * 发起人撤回运行中实例：终止引擎侧流程并归档清理镜像表。
     *
     * @param instance 运行中实例（调用方已完成属主与状态校验）
     * @param username 操作人
     * @param reason   撤回原因（写入引擎历史）
     */
    void cancelInstance(WfInstance instance, String username, String reason);

    List<WfReturnNodeDTO> listReturnableNodes(Long taskId, Long userId);
}
