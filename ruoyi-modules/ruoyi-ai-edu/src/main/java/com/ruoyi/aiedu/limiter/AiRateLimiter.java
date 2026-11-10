package com.ruoyi.aiedu.limiter;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import com.ruoyi.common.core.exception.ServiceException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * AI 接口级限流器，基于 Sentinel 滑动窗口。
 */
@Component
public class AiRateLimiter {

    @Value("${aiedu.sentinel.enabled:false}")
    private boolean enabled;

    /**
     * 静态规则集合，启动时注册。商用环境推荐改为 Nacos 动态加载。
     */
    private static final List<FlowRule> DEFAULT_RULES = List.of(
            rule("ai:question:generate", 5),
            rule("ai:lesson:generate", 3),
            rule("ai:essay:correct", 3),
            rule("ai:order:create", 2),
            rule("ai:order:mockPay", 1),
            rule("ai:pay:callback", 10),
            // 教师协同
            rule("ai:teacher:class:create", 5),
            rule("ai:teacher:class:join", 2),
            rule("ai:teacher:class:dismiss", 2),
            rule("ai:teacher:assignment:publish", 2),
            rule("ai:teacher:assignment:withdraw", 2),
            rule("ai:teacher:warning:scan", 1),
            // 家校沟通
            rule("ai:message:send", 5),
            rule("ai:teacher:notification:publish", 2),
            // 家长绑定申请（按手机号找人，防止被用来批量探测）
            rule("ai:parent:bind:apply", 1)
    );

    @PostConstruct
    public void initRules() {
        if (!enabled) {
            return;
        }
        List<FlowRule> rules = new ArrayList<>(DEFAULT_RULES);
        FlowRuleManager.loadRules(rules);
    }

    private static FlowRule rule(String resource, double qps) {
        FlowRule rule = new FlowRule(resource);
        rule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        rule.setCount(qps);
        return rule;
    }

    /**
     * 业务调用前必须先 try-enter；释放由 try-with-resources 自动完成。
     */
    public void enter(String resource) {
        if (!enabled) {
            return;
        }
        try (Entry ignored = SphU.entry(resource)) {
            // 占位：占用名额，无需任何业务逻辑
        } catch (BlockException ex) {
            throw new ServiceException("操作过于频繁，请稍后再试");
        }
    }
}
