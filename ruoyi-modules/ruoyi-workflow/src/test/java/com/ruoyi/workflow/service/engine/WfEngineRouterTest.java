package com.ruoyi.workflow.service.engine;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfDefinition;
import com.ruoyi.workflow.domain.WfInstance;
import com.ruoyi.workflow.engine.WfEngineTypes;

class WfEngineRouterTest {

    @Test
    void testNormalizeDefaultsToLinear() {
        assertThat(WfEngineTypes.normalize(null)).isEqualTo(WfConstants.ENGINE_LINEAR);
        assertThat(WfEngineTypes.normalize("")).isEqualTo(WfConstants.ENGINE_LINEAR);
        assertThat(WfEngineTypes.normalize("bpmn")).isEqualTo(WfConstants.ENGINE_BPMN);
    }

    @Test
    void testLinearEngineSupportsDefinition() {
        WfLinearProcessEngine linear = new WfLinearProcessEngine();
        WfDefinition def = new WfDefinition();
        def.setEngineType(WfConstants.ENGINE_LINEAR);
        assertThat(linear.supportsDefinition(def)).isTrue();

        def.setEngineType(WfConstants.ENGINE_BPMN);
        assertThat(linear.supportsDefinition(def)).isFalse();
    }

    @Test
    void testBpmnInstanceDetection() {
        WfInstance instance = new WfInstance();
        instance.setEngineType(WfConstants.ENGINE_BPMN);
        assertThat(WfEngineTypes.isBpmnInstance(instance)).isTrue();
    }
}
