package com.ruoyi.workflow.callback;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import com.ruoyi.workflow.domain.WfInstance;

@Component
public class WfInstanceTerminalPublisher {

    private final ApplicationEventPublisher eventPublisher;
    private final WfInstanceTerminalProperties properties;

    public WfInstanceTerminalPublisher(ApplicationEventPublisher eventPublisher,
                                       WfInstanceTerminalProperties properties) {
        this.eventPublisher = eventPublisher;
        this.properties = properties;
    }

    public void publishTerminal(WfInstance instance) {
        if (!properties.isEnabled() || instance == null) {
            return;
        }
        WfInstanceTerminalSnapshot snapshot = WfInstanceTerminalSnapshot.from(instance);
        if (snapshot == null) {
            return;
        }
        eventPublisher.publishEvent(new WfInstanceTerminalEvent(this, snapshot));
    }
}
