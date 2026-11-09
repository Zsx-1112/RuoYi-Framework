package com.ruoyi.workflow.service.support;

import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.workflow.config.WfDefinitionCacheProperties;
import com.ruoyi.workflow.domain.WfDefinition;
import com.ruoyi.workflow.engine.WfGraphDefinition;
import com.ruoyi.workflow.engine.WfGraphEngine;
import com.ruoyi.workflow.mapper.WfDefinitionMapper;

/**
 * 流程定义解析缓存（Redis）。
 * <p>
 * 定义内容在发布后不可变，按 defId 缓存已解析的 LINEAR 图与 BPMN 内容，
 * 避免审批主链路重复查库与 JSON 解析；发布/更新/归档/删除时主动失效。
 * Redis 不可用时降级为直查数据库，绝不影响审批正确性。
 *
 * @author ruoyi
 * @since 2026-09-30
 */
@Component
public class WfDefinitionCache {

    private static final Logger log = LoggerFactory.getLogger(WfDefinitionCache.class);

    private static final String GRAPH_KEY_PREFIX = "wf:def:graph:";
    private static final String CONTENT_KEY_PREFIX = "wf:def:content:";

    private final RedisService redisService;
    private final WfDefinitionMapper wfDefinitionMapper;
    private final WfDefinitionCacheProperties properties;

    public WfDefinitionCache(RedisService redisService, WfDefinitionMapper wfDefinitionMapper,
                             WfDefinitionCacheProperties properties) {
        this.redisService = redisService;
        this.wfDefinitionMapper = wfDefinitionMapper;
        this.properties = properties;
    }

    public WfGraphDefinition getGraph(Long defId) {
        if (defId == null) {
            return null;
        }
        if (!properties.isEnabled()) {
            return loadGraph(defId);
        }
        String key = GRAPH_KEY_PREFIX + defId;
        try {
            WfGraphDefinition cached = redisService.getCacheObject(key);
            if (cached != null) {
                return cached;
            }
        } catch (Exception e) {
            log.warn("读取流程定义图缓存失败，降级查库: defId={}, err={}", defId, e.getMessage());
        }
        WfGraphDefinition graph = loadGraph(defId);
        if (graph != null) {
            put(key, graph);
        }
        return graph;
    }

    public String getContent(Long defId) {
        if (defId == null) {
            return null;
        }
        if (!properties.isEnabled()) {
            return loadContent(defId);
        }
        String key = CONTENT_KEY_PREFIX + defId;
        try {
            String cached = redisService.getCacheObject(key);
            if (StringUtils.isNotEmpty(cached)) {
                return cached;
            }
        } catch (Exception e) {
            log.warn("读取流程定义内容缓存失败，降级查库: defId={}, err={}", defId, e.getMessage());
        }
        String content = loadContent(defId);
        if (StringUtils.isNotEmpty(content)) {
            put(key, content);
        }
        return content;
    }

    public void evict(Long defId) {
        if (defId == null || !properties.isEnabled()) {
            return;
        }
        try {
            redisService.deleteObject(GRAPH_KEY_PREFIX + defId);
            redisService.deleteObject(CONTENT_KEY_PREFIX + defId);
        } catch (Exception e) {
            log.warn("清除流程定义缓存失败: defId={}, err={}", defId, e.getMessage());
        }
    }

    private WfGraphDefinition loadGraph(Long defId) {
        WfDefinition definition = wfDefinitionMapper.selectWfDefinitionByDefId(defId);
        if (definition == null || StringUtils.isEmpty(definition.getContent())) {
            return null;
        }
        return WfGraphEngine.parse(definition.getContent());
    }

    private String loadContent(Long defId) {
        WfDefinition definition = wfDefinitionMapper.selectWfDefinitionByDefId(defId);
        return definition == null ? null : definition.getContent();
    }

    private void put(String key, Object value) {
        try {
            redisService.setCacheObject(key, value, properties.getTtlSeconds(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("写入流程定义缓存失败: key={}, err={}", key, e.getMessage());
        }
    }
}
