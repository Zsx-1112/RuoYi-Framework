package com.ruoyi.workflow.service;

import java.util.List;

import com.ruoyi.workflow.domain.dto.WfCompleteTaskDTO;
import com.ruoyi.workflow.domain.dto.WfAddSignTaskDTO;
import com.ruoyi.workflow.domain.dto.WfReturnNodeDTO;
import com.ruoyi.workflow.domain.dto.WfReturnTaskDTO;
import com.ruoyi.workflow.domain.dto.WfTransferTaskDTO;


public interface IWfProcessService {

    Long startProcess(String defKey, String businessType, String businessKey, String title, String variablesJson,
                      Long startUserId, String createBy);

    void completeTask(WfCompleteTaskDTO dto, Long userId, String username);

    void transferTask(WfTransferTaskDTO dto, Long userId, String username);

    void returnTask(WfReturnTaskDTO dto, Long userId, String username);

    void addSignTask(WfAddSignTaskDTO dto, Long userId, String username);

    List<WfReturnNodeDTO> listReturnableNodes(Long taskId, Long userId);
}
