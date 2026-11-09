package com.ruoyi.workflow.service.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.workflow.config.WfDefinitionCacheProperties;
import com.ruoyi.workflow.domain.WfDefinition;
import com.ruoyi.workflow.engine.WfGraphDefinition;
import com.ruoyi.workflow.engine.WfGraphEngine;
import com.ruoyi.workflow.mapper.WfDefinitionMapper;

/**
 * WfDefinitionCache 缓存与降级特征测试。
 *
 * @author ruoyi
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class WfDefinitionCacheTest {

    private static final String LINEAR_JSON = """
            {
              "startNode": "start",
              "nodes": {
                "start": {"type": "start", "next": "approve"},
                "approve": {"type": "task", "name": "审批", "next": "end"},
                "end": {"type": "end"}
              }
            }
            """;

    @Mock
    private RedisService redisService;
    @Mock
    private WfDefinitionMapper wfDefinitionMapper;

    private WfDefinitionCacheProperties properties;
    private WfDefinitionCache cache;

    @BeforeEach
    void setUp() {
        properties = new WfDefinitionCacheProperties();
        cache = new WfDefinitionCache(redisService, wfDefinitionMapper, properties);
    }

    @Test
    void testGetGraphLoadsFromDbAndCachesOnMiss() {
        when(wfDefinitionMapper.selectWfDefinitionByDefId(10L)).thenReturn(definition(LINEAR_JSON));

        WfGraphDefinition graph = cache.getGraph(10L);

        assertThat(graph).isNotNull();
        verify(redisService).setCacheObject(eq("wf:def:graph:10"), any(), eq(3600L), eq(TimeUnit.SECONDS));
    }

    @Test
    void testGetGraphUsesCachedValueWithoutHittingDb() {
        WfGraphDefinition cached = WfGraphEngine.parse(LINEAR_JSON);
        when(redisService.getCacheObject("wf:def:graph:10")).thenReturn(cached);

        WfGraphDefinition graph = cache.getGraph(10L);

        assertThat(graph).isSameAs(cached);
        verify(wfDefinitionMapper, never()).selectWfDefinitionByDefId(any());
    }

    @Test
    void testGetGraphDegradesToDbWhenRedisFails() {
        when(redisService.getCacheObject(anyString())).thenThrow(new RuntimeException("redis down"));
        when(wfDefinitionMapper.selectWfDefinitionByDefId(10L)).thenReturn(definition(LINEAR_JSON));

        assertThatCode(() -> assertThat(cache.getGraph(10L)).isNotNull()).doesNotThrowAnyException();
    }

    @Test
    void testEvictDeletesGraphAndContentKeys() {
        cache.evict(10L);

        verify(redisService).deleteObject("wf:def:graph:10");
        verify(redisService).deleteObject("wf:def:content:10");
    }

    @Test
    void testDisabledCacheSkipsRedis() {
        properties.setEnabled(false);
        when(wfDefinitionMapper.selectWfDefinitionByDefId(10L)).thenReturn(definition(LINEAR_JSON));

        assertThat(cache.getGraph(10L)).isNotNull();
        assertThat(cache.getContent(10L)).isEqualTo(LINEAR_JSON);
        verify(redisService, never()).getCacheObject(anyString());
        verify(redisService, never()).setCacheObject(anyString(), any(), any(), any());
    }

    private static WfDefinition definition(String content) {
        WfDefinition def = new WfDefinition();
        def.setDefId(10L);
        def.setDefKey("leave_flow");
        def.setContent(content);
        return def;
    }
}
