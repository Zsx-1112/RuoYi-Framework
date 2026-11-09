package com.ruoyi.workflow.callback;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import com.ruoyi.workflow.domain.WfInstance;

@ExtendWith(MockitoExtension.class)
class WfInstanceTerminalPublisherTest {

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private WfInstanceTerminalProperties properties;

    @InjectMocks
    private WfInstanceTerminalPublisher publisher;

    @Test
    void publishTerminalEmitsEventWhenEnabled() {
        when(properties.isEnabled()).thenReturn(true);
        WfInstance instance = sampleInstance();

        publisher.publishTerminal(instance);

        ArgumentCaptor<WfInstanceTerminalEvent> captor = ArgumentCaptor.forClass(WfInstanceTerminalEvent.class);
        verify(eventPublisher).publishEvent(captor.capture());
        WfInstanceTerminalSnapshot snapshot = captor.getValue().getSnapshot();
        assertThat(snapshot.getInstanceId()).isEqualTo(601L);
        assertThat(snapshot.getBusinessType()).isEqualTo("leave");
    }

    @Test
    void publishTerminalSkipsWhenDisabled() {
        when(properties.isEnabled()).thenReturn(false);
        publisher.publishTerminal(sampleInstance());
        verify(eventPublisher, never()).publishEvent(any());
    }

    private static WfInstance sampleInstance() {
        WfInstance instance = new WfInstance();
        instance.setInstanceId(601L);
        instance.setDefId(10L);
        instance.setDefKey("leave_approval");
        instance.setBusinessType("leave");
        instance.setBusinessKey("BK-001");
        instance.setStatus("1");
        return instance;
    }
}
