package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.dto.AiTemplateQueryDTO;
import com.ruoyi.aiedu.domain.dto.AiTemplateSaveDTO;
import com.ruoyi.aiedu.domain.dto.AiTemplateUseDTO;
import com.ruoyi.aiedu.domain.vo.AiTemplateDetailVO;
import com.ruoyi.aiedu.domain.vo.AiTemplatePageVO;

import java.util.List;

public interface IAiTemplateService {
    AiTemplateDetailVO saveTemplate(Long userId, String username, AiTemplateSaveDTO dto);

    AiTemplatePageVO listTemplates(Long userId, AiTemplateQueryDTO queryDTO);

    AiTemplateDetailVO detailTemplate(Long userId, Long templateId);

    AiTemplateDetailVO useTemplate(Long userId, String username, AiTemplateUseDTO dto);

    AiTemplateDetailVO latestTemplate(Long userId, String moduleType);

    List<AiTemplateDetailVO> recentTemplates(Long userId, String moduleType, Integer limit);
}
