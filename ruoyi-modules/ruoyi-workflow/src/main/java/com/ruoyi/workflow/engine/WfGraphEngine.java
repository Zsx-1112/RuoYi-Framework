package com.ruoyi.workflow.engine;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;

/**
 * Serial workflow graph: start -> task* -> end.
 *
 * @author ruoyi
 */
public final class WfGraphEngine {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final int MAX_GUARD = 512;

    private WfGraphEngine() {
    }

    public static WfGraphDefinition parse(String json) {
        if (StringUtils.isEmpty(json)) {
            throw new ServiceException("Graph content is empty");
        }
        try {
            WfGraphDefinition def = MAPPER.readValue(json, WfGraphDefinition.class);
            validate(def);
            return def;
        } catch (JsonProcessingException e) {
            throw new ServiceException("Invalid graph JSON: " + e.getOriginalMessage());
        }
    }

    private static void validate(WfGraphDefinition g) {
        if (g == null || StringUtils.isEmpty(g.getStartNode()) || g.getNodes() == null || g.getNodes().isEmpty()) {
            throw new ServiceException("Graph needs startNode and nodes");
        }
        if (!g.getNodes().containsKey(g.getStartNode())) {
            throw new ServiceException("startNode not found in nodes");
        }

        int taskCount = 0;
        boolean hasEnd = false;
        for (Map.Entry<String, WfNodeSpec> entry : g.getNodes().entrySet()) {
            String nodeId = entry.getKey();
            WfNodeSpec node = entry.getValue();
            if (StringUtils.isEmpty(nodeId) || node == null || StringUtils.isEmpty(node.getType())) {
                throw new ServiceException("Node id/type is required");
            }
            String type = node.getType().toLowerCase();
            if ("end".equals(type)) {
                hasEnd = true;
                continue;
            }
            if (!"start".equals(type) && !"task".equals(type)) {
                throw new ServiceException("Unsupported node type: " + node.getType());
            }
            if ("task".equals(type)) {
                taskCount++;
            }
            if (StringUtils.isEmpty(node.getNext())) {
                throw new ServiceException("Node next is required: " + nodeId);
            }
            if (!g.getNodes().containsKey(node.getNext())) {
                throw new ServiceException("Node next target missing: " + nodeId + " -> " + node.getNext());
            }
        }
        if (taskCount == 0) {
            throw new ServiceException("Graph must contain at least one task node");
        }
        if (!hasEnd) {
            throw new ServiceException("Graph must contain end node");
        }

        WfNodeSpec startSpec = g.getNodes().get(g.getStartNode());
        if (startSpec == null || !"start".equalsIgnoreCase(startSpec.getType())) {
            throw new ServiceException("startNode must be start type");
        }
        ensureLinearPathIsValid(g);
    }

    private static void ensureLinearPathIsValid(WfGraphDefinition g) {
        Set<String> visited = new HashSet<>();
        String nodeId = g.getStartNode();
        int guard = 0;
        while (nodeId != null && guard++ < MAX_GUARD) {
            if (!visited.add(nodeId)) {
                throw new ServiceException("Graph loop detected at node: " + nodeId);
            }
            WfNodeSpec node = g.getNodes().get(nodeId);
            if (node == null) {
                throw new ServiceException("Missing node: " + nodeId);
            }
            if ("end".equalsIgnoreCase(node.getType())) {
                return;
            }
            nodeId = node.getNext();
        }
        throw new ServiceException("Graph traversal exceeds max depth");
    }

    public static String firstUserTaskNodeId(WfGraphDefinition g) {
        String id = g.getStartNode();
        Map<String, WfNodeSpec> nodes = g.getNodes();
        int guard = 0;
        while (id != null && guard++ < MAX_GUARD) {
            WfNodeSpec spec = nodes.get(id);
            if (spec == null) {
                throw new ServiceException("Missing node: " + id);
            }
            if ("end".equalsIgnoreCase(spec.getType())) {
                throw new ServiceException("Invalid graph: start leads to end");
            }
            if ("task".equalsIgnoreCase(spec.getType())) {
                return id;
            }
            if ("start".equalsIgnoreCase(spec.getType())) {
                id = spec.getNext();
                continue;
            }
            throw new ServiceException("Unsupported node type: " + spec.getType());
        }
        throw new ServiceException("Cannot find first user task");
    }

    public static int taskNodeCount(WfGraphDefinition g) {
        int c = 0;
        for (WfNodeSpec n : g.getNodes().values()) {
            if (n != null && "task".equalsIgnoreCase(n.getType())) {
                c++;
            }
        }
        return c;
    }

    public static boolean isEndNode(WfGraphDefinition g, String nodeId) {
        WfNodeSpec spec = g.getNodes().get(nodeId);
        return spec != null && "end".equalsIgnoreCase(spec.getType());
    }

    public static String nextNodeIdAfterTask(WfGraphDefinition g, String taskNodeId) {
        WfNodeSpec spec = g.getNodes().get(taskNodeId);
        if (spec == null || !"task".equalsIgnoreCase(spec.getType())) {
            throw new ServiceException("Not a task node: " + taskNodeId);
        }
        return spec.getNext();
    }

    public static WfNodeSpec requireTaskNode(WfGraphDefinition g, String taskNodeId) {
        WfNodeSpec spec = g.getNodes().get(taskNodeId);
        if (spec == null || !"task".equalsIgnoreCase(spec.getType())) {
            throw new ServiceException("Invalid task node: " + taskNodeId);
        }
        return spec;
    }
}
