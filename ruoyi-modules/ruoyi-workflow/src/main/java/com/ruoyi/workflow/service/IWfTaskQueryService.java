package com.ruoyi.workflow.service;

import java.util.List;

import com.ruoyi.workflow.domain.WfTask;
import com.ruoyi.workflow.domain.WfTaskExt;

public interface IWfTaskQueryService {
    List<WfTask> selectTodoList(WfTask query);

    List<WfTask> selectDoneList(WfTask query);

    List<WfTask> selectInstanceTaskHistory(Long instanceId);

    List<WfTaskExt> selectInstanceTaskOperationHistory(Long instanceId);
}
