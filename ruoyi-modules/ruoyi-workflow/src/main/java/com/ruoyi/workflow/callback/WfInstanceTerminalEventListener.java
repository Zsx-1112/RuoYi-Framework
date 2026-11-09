package com.ruoyi.workflow.callback;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 实例终态事件监听器：事务提交后触发（AFTER_COMMIT，回滚不误发），
 * 回调异步执行，避免 Redis 发布等网络开销叠加在审批请求线程上。
 */
@Component
public class WfInstanceTerminalEventListener {

    private static final Logger log = LoggerFactory.getLogger(WfInstanceTerminalEventListener.class);

    private final List<WfInstanceTerminalCallback> callbacks;

    public WfInstanceTerminalEventListener(List<WfInstanceTerminalCallback> callbacks) {
        this.callbacks = callbacks;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTerminal(WfInstanceTerminalEvent event) {
        if (event == null || event.getSnapshot() == null) {
            return;
        }
        WfInstanceTerminalSnapshot snapshot = event.getSnapshot();
        for (WfInstanceTerminalCallback callback : callbacks) {
            try {
                callback.onTerminal(snapshot);
            } catch (Exception ex) {
                log.error("Workflow terminal callback failed: instanceId={}, callback={}",
                        snapshot.getInstanceId(), callback.getClass().getSimpleName(), ex);
            }
        }
    }
}
