
package com.ruoyi.workflow.utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.core.type.TypeReference;
import com.ruoyi.common.core.utils.StringUtils;

/**
 * 流程抄送配置解析工具。
 *
 * @author ruoyi
 * @since 2026-04-29
 */
public final class WfCcUtils {

    private static final Logger log = LoggerFactory.getLogger(WfCcUtils.class);

    private WfCcUtils() {
    }

    /**
     * 解析流程结束抄送用户。
     */
    public static List<Long> extractEndCcUserIds(String variablesJson) {
        Map<String, Object> root = parseRoot(variablesJson);
        if (root.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> out = new ArrayList<>();
        out.addAll(WfValueUtils.objectToLongList(root.get("wfCcUserIds")));
        out.addAll(WfValueUtils.objectToLongList(root.get("wf_cc_user_ids")));
        out.addAll(WfValueUtils.objectToLongList(root.get("ccUserIds")));
        out.addAll(WfValueUtils.objectToLongList(root.get("cc_user_ids")));
        return normalizeLongList(out);
    }

    /**
     * 解析节点到达时抄送用户。
     */
    @SuppressWarnings("unchecked")
    public static List<Long> extractNodeCcUserIds(String variablesJson, String nodeId) {
        if (StringUtils.isEmpty(nodeId)) {
            return Collections.emptyList();
        }
        Map<String, Object> root = parseRoot(variablesJson);
        if (root.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> out = new ArrayList<>();
        String key = nodeId.trim();
        String[] mapKeys = {"wfNodeCcUsers", "wf_node_cc_users", "wfNodeCcs", "wf_node_ccs"};
        for (String mapKey : mapKeys) {
            Object mapObj = root.get(mapKey);
            if (!(mapObj instanceof Map<?, ?>)) {
                continue;
            }
            Map<String, Object> map = (Map<String, Object>) mapObj;
            out.addAll(WfValueUtils.objectToLongList(map.get(key)));
            out.addAll(WfValueUtils.objectToLongList(map.get("*")));
        }
        return normalizeLongList(out);
    }

    private static Map<String, Object> parseRoot(String variablesJson) {
        if (StringUtils.isEmpty(variablesJson)) {
            return Collections.emptyMap();
        }
        try {
            Map<String, Object> root = WfJsonUtils.mapper().readValue(variablesJson,
                    new TypeReference<Map<String, Object>>() {
                    });
            return root == null ? Collections.emptyMap() : root;
        } catch (Exception e) {
            // 抄送是旁路能力，解析失败不应阻断流程终态归档；降级为无抄送并告警
            log.warn("解析抄送配置JSON失败，已降级为无抄送: {}", e.getMessage());
            return Collections.emptyMap();
        }
    }

    private static List<Long> normalizeLongList(Collection<Long> values) {
        if (values == null || values.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> set = new LinkedHashSet<>();
        for (Long v : values) {
            if (v != null && v > 0) {
                set.add(v);
            }
        }
        return new ArrayList<>(set);
    }
}
