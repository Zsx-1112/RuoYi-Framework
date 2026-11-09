
package com.ruoyi.workflow.service.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.web.page.PageDomain;
import com.ruoyi.common.core.web.page.TableSupport;
import com.ruoyi.workflow.domain.WfCc;
import com.ruoyi.workflow.mapper.WfCcMapper;
import com.ruoyi.workflow.service.IWfCcService;

/**
 * 流程抄送服务实现
 *
 * @author ruoyi
 * @since 2026-04-29
 */
@Service
public class WfCcServiceImpl implements IWfCcService {
    @Autowired
    private WfCcMapper wfCcMapper;

    /**
     * 两步查询：先对 wf_cc 单表分页，再按当页 instance_id 集合回表补展示字段，
     * 避免对 wf_instance/wf_task 及历史表的 union 全量聚合。
     */
    @Override
    public List<WfCc> selectMyCcList(WfCc query) {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        int pageNum = Math.min(Math.max(pageDomain.getPageNum(), 1), 10000);
        int pageSize = Math.min(Math.max(pageDomain.getPageSize(), 1), 200);
        PageHelper.startPage(pageNum, pageSize, "cc_id desc");
        List<WfCc> ccPage = wfCcMapper.selectMyCcPage(query);
        if (ccPage.isEmpty()) {
            return ccPage;
        }
        List<Long> ccIds = new ArrayList<>(ccPage.size());
        Set<Long> instanceIds = new LinkedHashSet<>();
        for (WfCc cc : ccPage) {
            ccIds.add(cc.getCcId());
            instanceIds.add(cc.getInstanceId());
        }
        Map<Long, WfCc> displayMap = new HashMap<>();
        for (WfCc display : wfCcMapper.selectCcDisplayByCcIds(ccIds, new ArrayList<>(instanceIds))) {
            displayMap.put(display.getCcId(), display);
        }
        // 原位替换，保留 PageHelper 的 Page 类型以维持总数
        for (int i = 0; i < ccPage.size(); i++) {
            WfCc enriched = displayMap.get(ccPage.get(i).getCcId());
            if (enriched != null) {
                ccPage.set(i, enriched);
            }
        }
        return ccPage;
    }

    @Override
    public int markRead(Long ccId, Long userId) {
        if (ccId == null || userId == null) {
            return 0;
        }
        return wfCcMapper.updateReadByCcId(ccId, userId, DateUtils.getNowDate());
    }

    @Override
    public int markAllRead(Long userId) {
        if (userId == null) {
            return 0;
        }
        return wfCcMapper.updateReadAllByUserId(userId, DateUtils.getNowDate());
    }

    @Override
    public int countUnread(Long userId) {
        if (userId == null) {
            return 0;
        }
        return wfCcMapper.countUnreadByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createCcRecords(Long instanceId, String nodeId, Collection<Long> userIds, Date createTime) {
        if (instanceId == null || userIds == null || userIds.isEmpty()) {
            return;
        }
        Date now = createTime == null ? DateUtils.getNowDate() : createTime;
        List<Long> normalized = normalizeUserIds(userIds);
        if (normalized.isEmpty()) {
            return;
        }
        List<WfCc> rows = new ArrayList<>();
        for (Long uid : normalized) {
            WfCc cc = new WfCc();
            cc.setInstanceId(instanceId);
            cc.setNodeId(nodeId);
            cc.setUserId(uid);
            cc.setIsRead("0");
            cc.setCreateTime(now);
            rows.add(cc);
        }
        if (!rows.isEmpty()) {
            wfCcMapper.insertWfCcBatch(rows);
        }
    }

    private List<Long> normalizeUserIds(Collection<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> set = new LinkedHashSet<>();
        for (Long uid : userIds) {
            if (uid != null && uid > 0) {
                set.add(uid);
            }
        }
        return new ArrayList<>(set);
    }
}

