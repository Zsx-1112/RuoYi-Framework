
package com.ruoyi.workflow.mapper;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Param;
import com.ruoyi.workflow.domain.WfUserDelegate;

/**
 * 用户委托代理 Mapper
 *
 * @author ruoyi
 * @since 2026-04-29
 */
public interface WfUserDelegateMapper {
    WfUserDelegate selectWfUserDelegateById(@Param("delegateId") Long delegateId);

    List<WfUserDelegate> selectWfUserDelegateList(WfUserDelegate query);

    int insertWfUserDelegate(WfUserDelegate delegate);

    int updateWfUserDelegate(WfUserDelegate delegate);

    int deleteWfUserDelegateByIds(@Param("delegateIds") Long[] delegateIds);

    int updateEnabled(@Param("delegateId") Long delegateId, @Param("enabled") String enabled,
                      @Param("updateBy") String updateBy, @Param("updateTime") Date updateTime);

    int countOverlap(@Param("delegatorId") Long delegatorId, @Param("processDefKey") String processDefKey,
                     @Param("startTime") Date startTime, @Param("endTime") Date endTime, @Param("excludeId") Long excludeId);
}

