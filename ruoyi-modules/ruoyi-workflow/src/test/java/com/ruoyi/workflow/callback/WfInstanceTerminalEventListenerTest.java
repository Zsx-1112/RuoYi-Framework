package com.ruoyi.workflow.callback;

import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.ruoyi.workflow.domain.WfInstance;

@ExtendWith(MockitoExtension.class)
class WfInstanceTerminalEventListenerTest {

    @Mock
    private WfInstanceTerminalCallback callback;

    @Test
    void onTerminalDispatchesToCallbacks() {
        WfInstanceTerminalEventListener listener = new WfInstanceTerminalEventListener(java.util.List.of(callback));
        WfInstance instance = new WfInstance();
        instance.setInstanceId(601L);
        instance.setBusinessType("leave");
        instance.setBusinessKey("BK-001");
        instance.setStatus("1");

        listener.onTerminal(new WfInstanceTerminalEvent(this, WfInstanceTerminalSnapshot.from(instance)));

        verify(callback).onTerminal(org.mockito.ArgumentMatchers.any(WfInstanceTerminalSnapshot.class));
    }
}
