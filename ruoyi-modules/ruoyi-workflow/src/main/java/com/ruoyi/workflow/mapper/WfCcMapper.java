
package com.ruoyi.workflow.mapper;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Param;
import com.ruoyi.workflow.domain.WfCc;

/**
 * 流程抄送 Mapper
 *
 * @author ruoyi
 * @since 2026-04-29
 */
public interface WfCcMapper {
    /**
     * 分页查询个人抄送行（仅 wf_cc 单表，避免全表 union 聚合）。
     */
    List<WfCc> selectMyCcPage(WfCc query);

    /**
     * 按当页 cc_id / instance_id 集合回表补齐展示字段。
     */
    List<WfCc> selectCcDisplayByCcIds(@Param("ccIds") List<Long> ccIds, @Param("instanceIds") List<Long> instanceIds);

    int insertWfCcBatch(@Param("rows") List<WfCc> rows);

    int updateReadByCcId(@Param("ccId") Long ccId, @Param("userId") Long userId, @Param("readTime") Date readTime);

    int updateReadAllByUserId(@Param("userId") Long userId, @Param("readTime") Date readTime);

    int countUnreadByUserId(@Param("userId") Long userId);

    int countCcByInstanceAndUser(@Param("instanceId") Long instanceId, @Param("userId") Long userId);
}

