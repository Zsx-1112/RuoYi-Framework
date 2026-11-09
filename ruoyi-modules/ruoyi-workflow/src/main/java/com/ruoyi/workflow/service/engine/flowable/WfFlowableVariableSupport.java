package com.ruoyi.workflow.service.engine.flowable;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.utils.StringUtils;

/**
 * Converts workflow variablesJson to Flowable process variables.
 */
@Component
public class WfFlowableVariableSupport {

    private static final ObjectMapper JSON_MAPPER = new ObjectMapper();

    public Map<String, Object> toProcessVariables(String variablesJson) {
        if (StringUtils.isEmpty(variablesJson)) {
            return new HashMap<>();
        }
        try {
            Map<String, Object> parsed = JSON_MAPPER.readValue(variablesJson, new TypeReference<Map<String, Object>>() {
            });
            return parsed == null ? new HashMap<>() : new HashMap<>(parsed);
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    public Long parseAssigneeUserId(Object raw) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof Number number) {
            return number.longValue();
        }
        String text = String.valueOf(raw).trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
