package com.ruoyi.aiedu.service.impl;

import static com.ruoyi.aiedu.constant.AiBizType.ESSAY;
import static com.ruoyi.aiedu.constant.AiBizType.LESSON;
import static com.ruoyi.aiedu.constant.AiBizType.QUESTION;

import com.ruoyi.aiedu.domain.AiTemplate;
import com.ruoyi.aiedu.domain.dto.AiTemplateQueryDTO;
import com.ruoyi.aiedu.domain.dto.AiTemplateSaveDTO;
import com.ruoyi.aiedu.domain.dto.AiTemplateUseDTO;
import com.ruoyi.aiedu.domain.vo.AiTemplateDetailVO;
import com.ruoyi.aiedu.domain.vo.AiTemplateListItemVO;
import com.ruoyi.aiedu.domain.vo.AiTemplatePageVO;
import com.ruoyi.aiedu.mapper.AiTemplateMapper;
import com.ruoyi.aiedu.service.IAiTemplateService;
import com.ruoyi.aiedu.util.AiEduUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class AiTemplateServiceImpl implements IAiTemplateService {

    private static final int DEFAULT_LIMIT = 6;

    @Resource
    private AiTemplateMapper aiTemplateMapper;

    /**
     * 保存模板（新增或更新），根据 templateId 是否为空判断。
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param dto      模板保存参数
     * @return 模板详情
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiTemplateDetailVO saveTemplate(Long userId, String username, AiTemplateSaveDTO dto) {
        Date now = DateUtils.getNowDate();
        if (dto.getTemplateId() == null) {
            AiTemplate template = new AiTemplate();
            template.setUserId(userId);
            template.setModuleType(trim(dto.getModuleType()));
            template.setName(trim(dto.getName()));
            template.setPayloadJson(dto.getPayloadJson());
            template.setLastUsedTime(now);
            template.setCreateBy(username);
            template.setCreateTime(now);
            template.setUpdateBy(username);
            template.setUpdateTime(now);
            aiTemplateMapper.insertAiTemplate(template);
            return detailTemplate(userId, template.getTemplateId());
        }
        AiTemplate current = requireTemplate(userId, dto.getTemplateId());
        current.setModuleType(trim(dto.getModuleType()));
        current.setName(trim(dto.getName()));
        current.setPayloadJson(dto.getPayloadJson());
        current.setUpdateBy(username);
        current.setUpdateTime(now);
        aiTemplateMapper.updateAiTemplate(current);
        return detailTemplate(userId, current.getTemplateId());
    }

    /**
     * 分页查询用户的模板列表。
     *
     * @param userId   用户ID
     * @param queryDTO 查询参数（含分页和模块类型过滤）
     * @return 分页模板列表
     */
    @Override
    public AiTemplatePageVO listTemplates(Long userId, AiTemplateQueryDTO queryDTO) {
        int pageNum = Math.max(1, queryDTO == null || queryDTO.getPageNum() == null ? 1 : queryDTO.getPageNum());
        int pageSize = Math.max(1, queryDTO == null || queryDTO.getPageSize() == null ? 10 : queryDTO.getPageSize());
        String moduleType = queryDTO == null ? null : trim(queryDTO.getModuleType());
        int offset = (pageNum - 1) * pageSize;
        List<AiTemplate> records = aiTemplateMapper.selectAiTemplateListByUser(userId, moduleType, offset, pageSize);
        List<AiTemplateListItemVO> rows = new ArrayList<>();
        for (AiTemplate record : records) {
            rows.add(toListItem(record));
        }
        AiTemplatePageVO page = new AiTemplatePageVO();
        page.setPageNum(pageNum);
        page.setPageSize(pageSize);
        page.setTotal(aiTemplateMapper.countAiTemplateByUser(userId, moduleType));
        page.setRows(rows);
        return page;
    }

    /**
     * 获取模板详情。
     *
     * @param userId     用户ID
     * @param templateId 模板ID
     * @return 模板详情
     */
    @Override
    public AiTemplateDetailVO detailTemplate(Long userId, Long templateId) {
        return toDetail(requireTemplate(userId, templateId));
    }

    /**
     * 使用模板，更新最后使用时间。
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param dto      模板使用参数
     * @return 模板详情
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiTemplateDetailVO useTemplate(Long userId, String username, AiTemplateUseDTO dto) {
        AiTemplate template = requireTemplate(userId, dto.getTemplateId());
        Date now = DateUtils.getNowDate();
        aiTemplateMapper.updateLastUsedTime(template.getTemplateId(), userId, now, username, now);
        return detailTemplate(userId, template.getTemplateId());
    }

    /**
     * 获取用户指定模块类型的最近使用模板。
     *
     * @param userId     用户ID
     * @param moduleType 模块类型
     * @return 模板详情，不存在则返回 null
     */
    @Override
    public AiTemplateDetailVO latestTemplate(Long userId, String moduleType) {
        if (!StringUtils.hasText(moduleType)) {
            return null;
        }
        AiTemplate template = aiTemplateMapper.selectLatestByUserAndModule(userId, trim(moduleType));
        return template == null ? null : toDetail(template);
    }

    /**
     * 获取用户指定模块类型的最近使用模板列表。
     *
     * @param userId     用户ID
     * @param moduleType 模块类型
     * @param limit      返回条数限制
     * @return 模板详情列表
     */
    @Override
    public List<AiTemplateDetailVO> recentTemplates(Long userId, String moduleType, Integer limit) {
        int finalLimit = Math.max(1, limit == null ? DEFAULT_LIMIT : limit);
        List<AiTemplate> records = aiTemplateMapper.selectRecentByUser(userId, trim(moduleType), finalLimit);
        List<AiTemplateDetailVO> rows = new ArrayList<>();
        for (AiTemplate record : records) {
            rows.add(toDetail(record));
        }
        return rows;
    }

    /**
     * 获取并校验模板存在性和访问权限。
     *
     * @param userId     用户ID
     * @param templateId 模板ID
     * @return 模板实体
     * @throws ServiceException 如果模板不存在或无权限
     */
    private AiTemplate requireTemplate(Long userId, Long templateId) {
        AiTemplate template = aiTemplateMapper.selectAiTemplateByIdAndUser(templateId, userId);
        if (template == null) {
            throw new ServiceException("模板不存在或无权限访问");
        }
        return template;
    }

    /**
     * 模板实体转详情视图对象。
     *
     * @param template 模板实体
     * @return 模板详情视图对象
     */
    private AiTemplateDetailVO toDetail(AiTemplate template) {
        AiTemplateDetailVO vo = new AiTemplateDetailVO();
        vo.setTemplateId(template.getTemplateId());
        vo.setModuleType(template.getModuleType());
        vo.setName(template.getName());
        vo.setPayloadJson(template.getPayloadJson());
        vo.setLastUsedTime(template.getLastUsedTime());
        vo.setCreateTime(template.getCreateTime());
        vo.setUpdateTime(template.getUpdateTime());
        return vo;
    }

    /**
     * 模板实体转列表项视图对象。
     *
     * @param template 模板实体
     * @return 模板列表项视图对象
     */
    private AiTemplateListItemVO toListItem(AiTemplate template) {
        AiTemplateListItemVO vo = new AiTemplateListItemVO();
        vo.setTemplateId(template.getTemplateId());
        vo.setModuleType(template.getModuleType());
        vo.setName(template.getName());
        vo.setRoutePath(getRoutePath(template.getModuleType()));
        vo.setPayloadJson(template.getPayloadJson());
        vo.setUsageCount(0);
        vo.setLastUsedTime(template.getLastUsedTime());
        vo.setCreateTime(template.getCreateTime());
        vo.setUpdateTime(template.getUpdateTime());
        return vo;
    }

    /**
     * 根据模块类型获取前端路由路径。
     *
     * @param moduleType 模块类型
     * @return 路由路径
     */
    private String getRoutePath(String moduleType) {
        if (LESSON.equals(moduleType)) {
            return "/ai-edu/lesson";
        }
        if (QUESTION.equals(moduleType)) {
            return "/ai-edu/question";
        }
        if (ESSAY.equals(moduleType)) {
            return "/ai-edu/essay";
        }
        return "/ai-edu/home";
    }

    /**
     * 去除字符串前后空格。
     *
     * @param value 原始字符串
     * @return 去除空格后的字符串
     */
    private String trim(String value) {
        return AiEduUtils.trim(value);
    }
}
