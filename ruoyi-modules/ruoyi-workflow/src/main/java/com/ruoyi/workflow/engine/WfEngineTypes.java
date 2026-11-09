package com.ruoyi.workflow.engine;

import java.util.regex.Pattern;

import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfDefinition;
import com.ruoyi.workflow.domain.WfInstance;

/**
 * Process engine type helpers.
 */
public final class WfEngineTypes {

    private WfEngineTypes() {
    }

    public static String normalize(String engineType) {
        String normalized = StringUtils.trim(engineType);
        if (StringUtils.isEmpty(normalized)) {
            return WfConstants.ENGINE_LINEAR;
        }
        if (WfConstants.ENGINE_BPMN.equalsIgnoreCase(normalized)) {
            return WfConstants.ENGINE_BPMN;
        }
        if (WfConstants.ENGINE_LINEAR.equalsIgnoreCase(normalized)) {
            return WfConstants.ENGINE_LINEAR;
        }
        throw new ServiceException("Unsupported engine type: " + engineType);
    }

    public static boolean isBpmn(String engineType) {
        return WfConstants.ENGINE_BPMN.equals(normalize(engineType));
    }

    public static boolean isLinear(String engineType) {
        return !isBpmn(engineType);
    }

    public static boolean isBpmnDefinition(WfDefinition definition) {
        return definition != null && isBpmn(definition.getEngineType());
    }

    public static boolean isBpmnInstance(WfInstance instance) {
        return instance != null && isBpmn(instance.getEngineType());
    }

    /**
     * Loose check before full parse: BPMN XML should declare {@code definitions}.
     * Accepts unprefixed {@code <definitions} or prefixed e.g. {@code <bpmn:definitions} (Flowable/Camunda exports).
     */
    private static final Pattern BPMN_DEFINITIONS_OPEN = Pattern.compile("<(\\w+:)?definitions\\s", Pattern.CASE_INSENSITIVE);

    /**
     * Normalize payload that still "looks like" BPMN but failed loose checks due to BOM,
     * full-width angle brackets from copy/paste, or leading junk whitespace.
     */
    private static String normalizeXmlProbe(String raw) {
        if (raw == null) {
            return "";
        }
        String t = raw.trim().replace('\uFF1C', '<').replace('\uFF1E', '>');
        while (!t.isEmpty() && t.charAt(0) == '\uFEFF') {
            t = t.substring(1).trim();
        }
        return t;
    }

    /**
     * Outer trim plus BOM/full-width bracket normalization — same basis as {@link #looksLikeBpmnXml}.
     */
    public static String canonicalBpmnXmlProbe(String content) {
        String trimmed = StringUtils.trim(content);
        if (StringUtils.isEmpty(trimmed)) {
            return "";
        }
        return normalizeXmlProbe(trimmed);
    }

    public static boolean looksLikeBpmnXml(String content) {
        String probe = canonicalBpmnXmlProbe(content);
        if (StringUtils.isEmpty(probe)) {
            return false;
        }
        if (probe.startsWith("<?xml")) {
            return true;
        }
        if (probe.contains("<definitions")) {
            return true;
        }
        return BPMN_DEFINITIONS_OPEN.matcher(probe).find();
    }
}
