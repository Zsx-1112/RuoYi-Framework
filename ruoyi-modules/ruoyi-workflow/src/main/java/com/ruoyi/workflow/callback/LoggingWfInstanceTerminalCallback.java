package com.ruoyi.workflow.callback;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingWfInstanceTerminalCallback implements WfInstanceTerminalCallback {

    private static final Logger log = LoggerFactory.getLogger(LoggingWfInstanceTerminalCallback.class);

    @Override
    public void onTerminal(WfInstanceTerminalSnapshot snapshot) {
        if (snapshot == null) {
            return;
        }
        log.info("Workflow instance terminal: instanceId={}, businessType={}, businessKey={}, status={}",
                snapshot.getInstanceId(), snapshot.getBusinessType(), snapshot.getBusinessKey(),
                snapshot.getStatus());
    }
}
