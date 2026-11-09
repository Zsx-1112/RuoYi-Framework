package com.ruoyi.workflow.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 抄送配置解析降级特征测试：非法 JSON 不应抛异常阻断流程终态。
 *
 * @author ruoyi
 */
class WfCcUtilsTest {

    @Test
    void testMalformedJsonDegradesToEmptyInsteadOfThrowing() {
        assertThatCode(() -> WfCcUtils.extractEndCcUserIds("{not-json"))
                .doesNotThrowAnyException();
        assertThat(WfCcUtils.extractEndCcUserIds("{not-json")).isEmpty();
        assertThat(WfCcUtils.extractNodeCcUserIds("{not-json", "apply")).isEmpty();
    }

    @Test
    void testValidJsonStillResolvesCcUsers() {
        List<Long> endCc = WfCcUtils.extractEndCcUserIds("{\"wfCcUserIds\":[1,2,2]}");
        assertThat(endCc).containsExactly(1L, 2L);

        List<Long> nodeCc = WfCcUtils.extractNodeCcUserIds(
                "{\"wfNodeCcUsers\":{\"apply\":[3,4]}}", "apply");
        assertThat(nodeCc).containsExactly(3L, 4L);
    }
}
