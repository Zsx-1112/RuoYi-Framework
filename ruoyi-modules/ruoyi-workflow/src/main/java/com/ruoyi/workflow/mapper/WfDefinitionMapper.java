package com.ruoyi.workflow.mapper;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import com.ruoyi.workflow.domain.WfDefinition;

/**
 * 流程定义 Mapper
 *
 * @author ruoyi
 */
public interface WfDefinitionMapper {
    WfDefinition selectWfDefinitionByDefId(Long defId);

    WfDefinition selectLatestEnabledByDefKey(String defKey);

    Integer selectMaxVersionByDefKey(String defKey);

    List<WfDefinition> selectWfDefinitionList(WfDefinition query);

    int insertWfDefinition(WfDefinition def);

    int updateWfDefinition(WfDefinition def);

    int updateStatusByDefKeyExcludeDefId(@Param("defKey") String defKey, @Param("fromStatus") String fromStatus,
                                         @Param("toStatus") String toStatus, @Param("excludeDefId") Long excludeDefId,
                                         @Param("updateBy") String updateBy, @Param("updateTime") Date updateTime);

    int deleteNodeAssigneeByDefId(@Param("defId") Long defId);

    int insertNodeAssigneeBatch(@Param("rows") List<Map<String, Object>> rows);

    int deleteWfDefinitionByDefId(Long defId);
}
