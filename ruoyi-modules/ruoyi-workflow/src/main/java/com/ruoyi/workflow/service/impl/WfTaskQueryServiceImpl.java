package com.ruoyi.workflow.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.core.web.page.TableSupport;
import com.ruoyi.common.core.web.page.PageDomain;
import com.ruoyi.workflow.domain.WfTask;
import com.ruoyi.workflow.domain.WfTaskExt;
import com.ruoyi.workflow.mapper.WfTaskMapper;
import com.ruoyi.workflow.service.IWfTaskQueryService;

@Service
public class WfTaskQueryServiceImpl implements IWfTaskQueryService {
    @Autowired
    private WfTaskMapper wfTaskMapper;

    @Override
    public List<WfTask> selectTodoList(WfTask query) {
        return wfTaskMapper.selectTodoList(query);
    }

    @Override
    public List<WfTask> selectDoneList(WfTask query) {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        int pageNum = Math.min(Math.max(pageDomain.getPageNum(), 1), 10000);
        int pageSize = Math.min(Math.max(pageDomain.getPageSize(), 1), 200);
        int limit = Math.min(pageNum * pageSize, 20000);
        PageHelper.startPage(pageNum, pageSize, "finish_time desc, task_id desc");
        return wfTaskMapper.selectDoneList(query, limit);
    }

    @Override
    public List<WfTask> selectInstanceTaskHistory(Long instanceId) {
        return wfTaskMapper.selectInstanceTaskHistory(instanceId);
    }

    @Override
    public List<WfTaskExt> selectInstanceTaskOperationHistory(Long instanceId) {
        return wfTaskMapper.selectInstanceTaskOperationHistory(instanceId);
    }
}
