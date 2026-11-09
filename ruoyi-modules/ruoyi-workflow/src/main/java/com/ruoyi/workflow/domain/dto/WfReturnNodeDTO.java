package com.ruoyi.workflow.domain.dto;

import java.io.Serial;
import java.io.Serializable;

/**
 * 可退回节点。
 *
 * @author ruoyi
 */
public class WfReturnNodeDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String nodeId;
    private String nodeName;

    public WfReturnNodeDTO() {
    }

    public WfReturnNodeDTO(String nodeId, String nodeName) {
        this.nodeId = nodeId;
        this.nodeName = nodeName;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }
}
