package com.ruoyi.aiedu.mapper;

import com.ruoyi.aiedu.domain.AiTemplate;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface AiTemplateMapper {
    int insertAiTemplate(AiTemplate template);

    int updateAiTemplate(AiTemplate template);

    AiTemplate selectAiTemplateByIdAndUser(@Param("templateId") Long templateId, @Param("userId") Long userId);

    List<AiTemplate> selectAiTemplateListByUser(@Param("userId") Long userId, @Param("moduleType") String moduleType,
                                                @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);

    Long countAiTemplateByUser(@Param("userId") Long userId, @Param("moduleType") String moduleType);

    int updateLastUsedTime(@Param("templateId") Long templateId, @Param("userId") Long userId,
                           @Param("lastUsedTime") Date lastUsedTime, @Param("updateBy") String updateBy,
                           @Param("updateTime") Date updateTime);

    AiTemplate selectLatestByUserAndModule(@Param("userId") Long userId, @Param("moduleType") String moduleType);

    List<AiTemplate> selectRecentByUser(@Param("userId") Long userId, @Param("moduleType") String moduleType,
                                        @Param("limit") Integer limit);
}
