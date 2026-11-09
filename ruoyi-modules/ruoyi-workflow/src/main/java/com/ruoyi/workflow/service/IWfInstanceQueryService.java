package com.ruoyi.workflow.service;

import java.util.List;

import com.ruoyi.workflow.domain.WfInstance;

/**
 * 流程实例查询与撤销
 *
 * @author ruoyi
 */
public interface IWfInstanceQueryService {
    List<WfInstance> selectMyInstances(WfInstance query);

    WfInstance selectWfInstanceById(Long instanceId);

    int cancelByStarter(Long instanceId, Long userId, String username);

    /**
     * 校验当前用户可查看该实例：管理员 / 发起人 / 任务参与人 / 抄送人，否则抛出异常。
     */
    void checkInstanceViewer(Long instanceId, Long userId);
}
