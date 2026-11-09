package com.ruoyi.workflow.callback;

import org.springframework.context.ApplicationEvent;

/**
 * Spring event published when a workflow instance reaches a terminal state.
 */
public class WfInstanceTerminalEvent extends ApplicationEvent {

    private final WfInstanceTerminalSnapshot snapshot;

    public WfInstanceTerminalEvent(Object source, WfInstanceTerminalSnapshot snapshot) {
        super(source);
        this.snapshot = snapshot;
    }

    public WfInstanceTerminalSnapshot getSnapshot() {
        return snapshot;
    }
}
