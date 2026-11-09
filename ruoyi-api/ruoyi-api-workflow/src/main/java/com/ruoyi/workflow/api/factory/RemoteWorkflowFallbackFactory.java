package com.ruoyi.workflow.api.factory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.workflow.api.RemoteWorkflowService;
import com.ruoyi.workflow.api.domain.WfStartProcessDTO;

/**
 * Workflow Feign fallback.
 *
 * @author ruoyi
 */
@Component
public class RemoteWorkflowFallbackFactory implements FallbackFactory<RemoteWorkflowService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteWorkflowFallbackFactory.class);

    @Override
    public RemoteWorkflowService create(Throwable cause) {
        // 带完整堆栈，便于排查（NPE 等 cause.getMessage() 为 null 的场景）
        log.error("Workflow service call failed", cause);
        return new RemoteWorkflowService() {
            @Override
            public R<Long> startProcessInner(WfStartProcessDTO dto, String source) {
                return R.fail("Start process failed: " + cause.getMessage());
            }
        };
    }
}
