package com.ruoyi.workflow.mapper;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Param;
import com.ruoyi.workflow.domain.WfTask;
import com.ruoyi.workflow.domain.WfTaskExt;

/**
 * 流程任务 Mapper
 *
 * @author ruoyi
 */
public interface WfTaskMapper {
    WfTask selectWfTaskById(Long taskId);

    /**
     * 历史归档后的任务快照（仅在运行表已无记录时使用）
     */
    WfTask selectHistoricWfTaskById(Long taskId);

    /**
     * 将仍为待办的当前用户任务变更为终态，用于并发幂等 CAS（where status=pending）。
     *
     * @return 影响行数 0 或 1
     */
    int updateWfTaskFinishIfPending(@Param("taskId") Long taskId, @Param("assigneeUserId") Long assigneeUserId,
                                    @Param("status") String status, @Param("comment") String comment, @Param("updateBy") String updateBy,
                                    @Param("updateTime") Date updateTime);

    /**
     * 转办 CAS：仅当任务仍为待办且经办人为预期用户时变更经办人（where status=pending）。
     *
     * @return 影响行数 0 或 1
     */
    int updateWfTaskTransferIfPending(@Param("taskId") Long taskId,
                                      @Param("expectAssigneeUserId") Long expectAssigneeUserId,
                                      @Param("assigneeUserId") Long assigneeUserId, @Param("taskType") String taskType,
                                      @Param("originalAssignee") Long originalAssignee, @Param("comment") String comment,
                                      @Param("updateBy") String updateBy, @Param("updateTime") Date updateTime);

    /**
     * 按引擎任务号取消待办镜像任务（仅 status=pending 行），用于镜像同步取消的并发安全。
     */
    int cancelPendingByEngineTaskIdIfPending(@Param("engineTaskId") String engineTaskId,
                                             @Param("updateBy") String updateBy, @Param("updateTime") Date updateTime);

    int insertWfTask(WfTask task);

    int updateWfTask(WfTask task);

    List<WfTask> selectTodoList(WfTask query);

    List<WfTask> selectDoneList(WfTask query, @Param("limit") int limit);

    List<WfTask> selectInstanceTaskHistory(@Param("instanceId") Long instanceId);

    int countPendingByInstanceAndNode(@Param("instanceId") Long instanceId, @Param("nodeId") String nodeId);

    int countPendingByInstanceNodeAndAssignee(@Param("instanceId") Long instanceId, @Param("nodeId") String nodeId,
                                              @Param("assigneeUserId") Long assigneeUserId);

    int cancelPendingByInstanceId(@Param("instanceId") Long instanceId, @Param("updateBy") String updateBy);

    int cancelPendingByInstanceAndNode(@Param("instanceId") Long instanceId, @Param("nodeId") String nodeId,
                                       @Param("updateBy") String updateBy);

    int insertHistoricByInstanceId(@Param("instanceId") Long instanceId);

    int deleteByInstanceId(@Param("instanceId") Long instanceId);

    List<Long> selectNodeAssigneeUserIds(@Param("defId") Long defId, @Param("nodeId") String nodeId,
                                         @Param("startUserId") Long startUserId);

    Long selectActiveDelegateUserId(@Param("delegatorId") Long delegatorId, @Param("defKey") String defKey,
                                    @Param("now") Date now);

    int insertTaskExt(@Param("taskId") Long taskId, @Param("operation") String operation,
                      @Param("fromUser") Long fromUser, @Param("toUser") Long toUser, @Param("comment") String comment,
                      @Param("createTime") Date createTime);

    List<WfTaskExt> selectInstanceTaskOperationHistory(@Param("instanceId") Long instanceId);

    WfTask selectPendingByEngineTaskId(@Param("engineTaskId") String engineTaskId);

    List<WfTask> selectPendingByInstanceId(@Param("instanceId") Long instanceId);

    /**
     * 统计用户是否参与过该实例（运行或历史任务经办人），用于查看权限校验。
     */
    int countTaskParticipation(@Param("instanceId") Long instanceId, @Param("userId") Long userId);
}
