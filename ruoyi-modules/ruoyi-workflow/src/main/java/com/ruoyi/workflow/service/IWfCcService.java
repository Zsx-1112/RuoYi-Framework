
package com.ruoyi.workflow.service;

import java.util.Collection;
import java.util.Date;
import java.util.List;

import com.ruoyi.workflow.domain.WfCc;

/**
 * 流程抄送服务
 *
 * @author ruoyi
 * @since 2026-04-29
 */
public interface IWfCcService {
    List<WfCc> selectMyCcList(WfCc query);

    int markRead(Long ccId, Long userId);

    int markAllRead(Long userId);

    int countUnread(Long userId);

    void createCcRecords(Long instanceId, String nodeId, Collection<Long> userIds, Date createTime);
}

