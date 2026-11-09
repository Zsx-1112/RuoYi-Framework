
package com.ruoyi.workflow.service;

import java.util.List;

import com.ruoyi.workflow.domain.WfUserDelegate;

/**
 * 用户委托代理服务
 *
 * @author ruoyi
 * @since 2026-04-29
 */
public interface IWfUserDelegateService {
    WfUserDelegate selectWfUserDelegateById(Long delegateId);

    /**
     * 查询本人（或管理员任意）的委托配置，非属主抛出异常。
     */
    WfUserDelegate selectOwnedWfUserDelegate(Long delegateId, Long userId);

    List<WfUserDelegate> selectWfUserDelegateList(WfUserDelegate query);

    int insertWfUserDelegate(WfUserDelegate delegate, Long userId, String username);

    int updateWfUserDelegate(WfUserDelegate delegate, Long userId, String username);

    int updateEnabled(Long delegateId, String enabled, Long userId, String username);

    int deleteWfUserDelegateByIds(Long[] delegateIds, Long userId);
}

