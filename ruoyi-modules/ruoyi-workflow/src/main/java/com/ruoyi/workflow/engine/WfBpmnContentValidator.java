package com.ruoyi.workflow.engine;

import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;

/**
 * Minimal BPMN XML validation before publish/deploy.
 */
public final class WfBpmnContentValidator {

    private WfBpmnContentValidator() {
    }

    public static void validate(String content) {
        String probe = WfEngineTypes.canonicalBpmnXmlProbe(content);
        if (StringUtils.isEmpty(probe)) {
            throw new ServiceException("BPMN content is empty");
        }
        if (!WfEngineTypes.looksLikeBpmnXml(content)) {
            throw new ServiceException("BPMN content must be XML with definitions element");
        }
        if (!probe.contains("<process")) {
            throw new ServiceException("BPMN content must contain at least one process");
        }
    }
}
