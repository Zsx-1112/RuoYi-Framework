package com.ruoyi.workflow.service.impl;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.web.page.TableSupport;
import com.ruoyi.common.core.web.page.PageDomain;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfInstance;
import com.ruoyi.workflow.mapper.WfCcMapper;
import com.ruoyi.workflow.mapper.WfInstanceMapper;
import com.ruoyi.workflow.mapper.WfTaskMapper;
import com.ruoyi.workflow.service.IWfInstanceQueryService;
import com.ruoyi.workflow.service.engine.WfEngineRouter;

@Service
public class WfInstanceQueryServiceImpl implements IWfInstanceQueryService {
    @Autowired
    private WfInstanceMapper wfInstanceMapper;
    @Autowired
    private WfTaskMapper wfTaskMapper;
    @Autowired
    private WfCcMapper wfCcMapper;
    @Autowired
    private WfEngineRouter wfEngineRouter;

    @Override
    public List<WfInstance> selectMyInstances(WfInstance query) {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        int pageNum = Math.min(Math.max(pageDomain.getPageNum(), 1), 10000);
        int pageSize = Math.min(Math.max(pageDomain.getPageSize(), 1), 200);
        int limit = Math.min(pageNum * pageSize, 20000);
        PageHelper.startPage(pageNum, pageSize, "instance_id desc");
        return wfInstanceMapper.selectMyInstances(query, limit);
    }

    @Override
    public WfInstance selectWfInstanceById(Long instanceId) {
        return wfInstanceMapper.selectWfInstanceById(instanceId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cancelByStarter(Long instanceId, Long userId, String username) {
        WfInstance instance = wfInstanceMapper.selectWfInstanceById(instanceId);
        validateCancelable(instance, userId);
        // 按引擎类型路由撤回：BPMN 实例必须同时删除 Flowable 运行时，否则留下孤儿流程
        wfEngineRouter.requireForInstance(instance).cancelInstance(instance, username, "cancelled by starter");
        return 1;
    }

    @Override
    public void checkInstanceViewer(Long instanceId, Long userId) {
        if (instanceId == null) {
            throw new ServiceException("Instance not found");
        }
        if (SecurityUtils.isAdmin(userId)) {
            return;
        }
        if (userId == null) {
            throw new ServiceException("无权查看该流程实例");
        }
        WfInstance instance = wfInstanceMapper.selectWfInstanceById(instanceId);
        if (instance == null) {
            throw new ServiceException("Instance not found");
        }
        if (Objects.equals(userId, instance.getStartUserId())) {
            return;
        }
        if (wfTaskMapper.countTaskParticipation(instanceId, userId) > 0) {
            return;
        }
        if (wfCcMapper.countCcByInstanceAndUser(instanceId, userId) > 0) {
            return;
        }
        throw new ServiceException("无权查看该流程实例");
    }

    private void validateCancelable(WfInstance instance, Long userId) {
        if (instance == null) {
            throw new ServiceException("Instance not found");
        }
        if (!Objects.equals(userId, instance.getStartUserId())) {
            throw new ServiceException("Only starter can cancel");
        }
        if (!WfConstants.INSTANCE_RUNNING.equals(instance.getStatus())) {
            throw new ServiceException("Only running instance can be cancelled");
        }
    }
}
