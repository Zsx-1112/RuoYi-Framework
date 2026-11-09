package com.ruoyi.workflow.engine;

import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WfGraphDefinition {
    private String startNode;
    private Map<String, WfNodeSpec> nodes = new LinkedHashMap<>();

    public String getStartNode() {
        return startNode;
    }

    public void setStartNode(String startNode) {
        this.startNode = startNode;
    }

    public Map<String, WfNodeSpec> getNodes() {
        return nodes;
    }

    public void setNodes(Map<String, WfNodeSpec> nodes) {
        this.nodes = nodes;
    }
}
