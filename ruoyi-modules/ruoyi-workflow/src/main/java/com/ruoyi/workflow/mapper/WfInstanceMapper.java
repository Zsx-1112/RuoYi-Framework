package com.ruoyi.workflow.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import com.ruoyi.workflow.domain.WfInstance;

/**
 * 流程实例 Mapper
 *
 * @author ruoyi
 */
public interface WfInstanceMapper {
    WfInstance selectWfInstanceById(Long instanceId);

    int countRunningByBusiness(@Param("businessType") String businessType, @Param("businessKey") String businessKey);

    int countByDefId(@Param("defId") Long defId);

    int countRunningByDefId(@Param("defId") Long defId);

    int insertHistoricByInstanceId(@Param("instanceId") Long instanceId);

    int deleteWfInstanceById(@Param("instanceId") Long instanceId);

    int insertWfInstance(WfInstance instance);

    int updateWfInstance(WfInstance instance);

    /**
     * 悲观锁锁定运行中实例行，用于会签最后完成者判定、加签防重等 check-then-act 串行化。
     */
    Long lockWfInstanceById(@Param("instanceId") Long instanceId);

    List<WfInstance> selectMyInstances(WfInstance query, @Param("limit") int limit);
}
