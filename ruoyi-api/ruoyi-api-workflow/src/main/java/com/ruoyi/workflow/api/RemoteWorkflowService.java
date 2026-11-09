package com.ruoyi.workflow.api;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.workflow.api.domain.WfStartProcessDTO;
import com.ruoyi.workflow.api.factory.RemoteWorkflowFallbackFactory;

/**
 * Remote workflow API.
 *
 * @author ruoyi
 */
@FeignClient(contextId = "remoteWorkflowService", value = ServiceNameConstants.WORKFLOW_SERVICE, fallbackFactory = RemoteWorkflowFallbackFactory.class)
public interface RemoteWorkflowService {

    @PostMapping("/instance/startInner")
    R<Long> startProcessInner(@RequestBody WfStartProcessDTO dto, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
