package com.ruoyi.workflow.callback;

/**
 * Hook for business systems when a workflow instance reaches terminal state.
 */
public interface WfInstanceTerminalCallback {

    void onTerminal(WfInstanceTerminalSnapshot snapshot);
}
