package com.ruoyi.workflow.service.engine.flowable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;

/**
 * Lightweight BPMN XML helpers (no full modeler dependency).
 */
public final class WfFlowableBpmnSupport {

    private static final Pattern FIRST_USER_TASK = Pattern.compile("<(?:\\w+:)?userTask\\b[^>]*\\bid=\"([^\"]+)\"");

    private static final Pattern USER_TASK_ID = Pattern.compile("<(?:\\w+:)?userTask\\b[^>]*\\bid=\"([^\"]+)\"");

    private static final Pattern PROCESS_ID = Pattern.compile("<(?:\\w+:)?process\\b[^>]*\\bid=\"([^\"]+)\"");

    /**
     * userTask 元素块（自闭合或含子元素）。
     */
    private static final Pattern USER_TASK_BLOCK = Pattern.compile(
            "<(?:\\w+:)?userTask\\b[^>]*?/>|<(?:\\w+:)?userTask\\b[^>]*?>.*?</(?:\\w+:)?userTask>", Pattern.DOTALL);

    private static final Pattern USER_TASK_BLOCK_ID = Pattern.compile("\\bid=\"([^\"]+)\"");

    private static final Pattern DOCUMENTATION_BLOCK = Pattern.compile(
            "<(?:\\w+:)?documentation[^>]*>(.*?)</(?:\\w+:)?documentation>", Pattern.DOTALL);

    /**
     * 或签约定：userTask 的 &lt;documentation&gt; 中包含 signType=any。
     */
    private static final Pattern SIGN_TYPE_ANY = Pattern.compile("signType\\s*=\\s*any", Pattern.CASE_INSENSITIVE);

    private WfFlowableBpmnSupport() {
    }

    public static String firstUserTaskId(String bpmnXml) {
        if (StringUtils.isEmpty(bpmnXml)) {
            throw new ServiceException("BPMN content is empty");
        }
        Matcher matcher = FIRST_USER_TASK.matcher(bpmnXml);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new ServiceException("BPMN must contain at least one userTask");
    }

    public static int userTaskCount(String bpmnXml) {
        return listUserTaskIdsInOrder(bpmnXml).size();
    }

    public static List<String> listUserTaskIdsInOrder(String bpmnXml) {
        if (StringUtils.isEmpty(bpmnXml)) {
            return List.of();
        }
        List<String> ids = new ArrayList<>();
        Matcher matcher = USER_TASK_ID.matcher(bpmnXml);
        while (matcher.find()) {
            ids.add(matcher.group(1));
        }
        return ids;
    }

    public static Map<String, Integer> userTaskOrder(String bpmnXml) {
        Map<String, Integer> order = new LinkedHashMap<>();
        List<String> ids = listUserTaskIdsInOrder(bpmnXml);
        for (int i = 0; i < ids.size(); i++) {
            order.put(ids.get(i), i);
        }
        return order;
    }

    public static void ensureReturnTargetBeforeCurrent(String bpmnXml, String targetNodeId, String currentNodeId) {
        Map<String, Integer> order = userTaskOrder(bpmnXml);
        Integer targetOrder = order.get(targetNodeId);
        Integer currentOrder = order.get(currentNodeId);
        if (targetOrder == null) {
            throw new ServiceException("Return target is not a user task: " + targetNodeId);
        }
        if (currentOrder == null) {
            throw new ServiceException("Current node is not a user task: " + currentNodeId);
        }
        if (targetOrder >= currentOrder) {
            throw new ServiceException("Return target must be before current node");
        }
    }

    public static String extractProcessId(String bpmnXml) {
        if (StringUtils.isEmpty(bpmnXml)) {
            return null;
        }
        Matcher matcher = PROCESS_ID.matcher(bpmnXml);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /**
     * 判断指定 userTask 是否为或签节点（documentation 中约定 signType=any），默认全会签。
     */
    public static boolean isAnySignNode(String bpmnXml, String nodeId) {
        if (StringUtils.isEmpty(bpmnXml) || StringUtils.isEmpty(nodeId)) {
            return false;
        }
        Matcher blockMatcher = USER_TASK_BLOCK.matcher(bpmnXml);
        while (blockMatcher.find()) {
            String block = blockMatcher.group();
            Matcher idMatcher = USER_TASK_BLOCK_ID.matcher(block);
            if (idMatcher.find() && nodeId.equals(idMatcher.group(1))) {
                Matcher docMatcher = DOCUMENTATION_BLOCK.matcher(block);
                return docMatcher.find() && SIGN_TYPE_ANY.matcher(docMatcher.group(1)).find();
            }
        }
        return false;
    }

    public static void assertProcessIdMatchesDefKey(String bpmnXml, String defKey) {
        if (StringUtils.isEmpty(defKey)) {
            return;
        }
        String processId = extractProcessId(bpmnXml);
        if (processId != null && !defKey.equals(processId)) {
            throw new ServiceException("BPMN process id must match defKey: " + defKey);
        }
    }

    public static String defaultTemplate(String processId, String processName) {
        String id = StringUtils.defaultIfEmpty(StringUtils.trim(processId), "process_1");
        String name = escapeXml(StringUtils.defaultIfEmpty(StringUtils.trim(processName), id));
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <definitions xmlns="http://www.omg.org/spec/BPMN/20100524/MODEL"
                  xmlns:flowable="http://flowable.org/bpmn"
                  targetNamespace="http://ruoyi.workflow">
                  <process id="%s" name="%s" isExecutable="true">
                    <startEvent id="start"/>
                    <sequenceFlow sourceRef="start" targetRef="approve"/>
                    <userTask id="approve" name="Approval" flowable:assignee="${assigneeUserId}"/>
                    <sequenceFlow sourceRef="approve" targetRef="end"/>
                    <endEvent id="end"/>
                  </process>
                </definitions>
                """.formatted(id, name);
    }

    private static String escapeXml(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
