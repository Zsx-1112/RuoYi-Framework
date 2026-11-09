
package com.ruoyi.workflow.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfUserDelegate;
import com.ruoyi.workflow.mapper.WfUserDelegateMapper;
import com.ruoyi.workflow.service.IWfUserDelegateService;

/**
 * 用户委托代理服务实现
 *
 * @author ruoyi
 * @since 2026-04-29
 */
@Service
public class WfUserDelegateServiceImpl implements IWfUserDelegateService {
    @Autowired
    private WfUserDelegateMapper wfUserDelegateMapper;

    @Override
    public WfUserDelegate selectWfUserDelegateById(Long delegateId) {
        return wfUserDelegateMapper.selectWfUserDelegateById(delegateId);
    }

    @Override
    public WfUserDelegate selectOwnedWfUserDelegate(Long delegateId, Long userId) {
        WfUserDelegate db = wfUserDelegateMapper.selectWfUserDelegateById(delegateId);
        if (db == null) {
            throw new ServiceException("委托配置不存在");
        }
        checkOwner(db.getDelegatorId(), userId);
        return db;
    }

    @Override
    public List<WfUserDelegate> selectWfUserDelegateList(WfUserDelegate query) {
        return wfUserDelegateMapper.selectWfUserDelegateList(query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertWfUserDelegate(WfUserDelegate delegate, Long userId, String username) {
        requireUserId(userId);
        if (!SecurityUtils.isAdmin(userId)) {
            // 委托授权是敏感操作：非管理员只能为本人创建委托，防止截获他人审批
            delegate.setDelegatorId(userId);
        }
        normalizeForSave(delegate);
        validateOverlap(delegate, null);
        delegate.setCreateBy(username);
        delegate.setCreateTime(DateUtils.getNowDate());
        return wfUserDelegateMapper.insertWfUserDelegate(delegate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateWfUserDelegate(WfUserDelegate delegate, Long userId, String username) {
        requireUserId(userId);
        if (delegate == null || delegate.getDelegateId() == null) {
            throw new ServiceException("delegateId is required");
        }
        WfUserDelegate db = wfUserDelegateMapper.selectWfUserDelegateById(delegate.getDelegateId());
        if (db == null) {
            throw new ServiceException("委托配置不存在");
        }
        checkOwner(db.getDelegatorId(), userId);
        if (!SecurityUtils.isAdmin(userId)) {
            delegate.setDelegatorId(db.getDelegatorId());
        }
        normalizeForSave(delegate);
        validateOverlap(delegate, delegate.getDelegateId());
        delegate.setUpdateBy(username);
        delegate.setUpdateTime(DateUtils.getNowDate());
        return wfUserDelegateMapper.updateWfUserDelegate(delegate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateEnabled(Long delegateId, String enabled, Long userId, String username) {
        requireUserId(userId);
        if (delegateId == null) {
            throw new ServiceException("delegateId is required");
        }
        String normalizedEnabled = StringUtils.trim(enabled);
        if (!WfConstants.DELEGATE_DISABLED.equals(normalizedEnabled)
                && !WfConstants.DELEGATE_ENABLED.equals(normalizedEnabled)) {
            throw new ServiceException("enabled must be 0 or 1");
        }
        WfUserDelegate db = wfUserDelegateMapper.selectWfUserDelegateById(delegateId);
        if (db == null) {
            throw new ServiceException("委托配置不存在");
        }
        checkOwner(db.getDelegatorId(), userId);
        if (WfConstants.DELEGATE_ENABLED.equals(normalizedEnabled)) {
            db.setEnabled(WfConstants.DELEGATE_ENABLED);
            validateOverlap(db, db.getDelegateId());
        }
        return wfUserDelegateMapper.updateEnabled(delegateId, normalizedEnabled, username, DateUtils.getNowDate());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteWfUserDelegateByIds(Long[] delegateIds, Long userId) {
        requireUserId(userId);
        if (delegateIds == null || delegateIds.length == 0) {
            return 0;
        }
        if (!SecurityUtils.isAdmin(userId)) {
            for (Long id : delegateIds) {
                WfUserDelegate db = wfUserDelegateMapper.selectWfUserDelegateById(id);
                if (db == null) {
                    continue;
                }
                checkOwner(db.getDelegatorId(), userId);
            }
        }
        return wfUserDelegateMapper.deleteWfUserDelegateByIds(delegateIds);
    }

    private void requireUserId(Long userId) {
        if (userId == null) {
            throw new ServiceException("userId is required");
        }
    }

    private void checkOwner(Long delegatorId, Long userId) {
        if (SecurityUtils.isAdmin(userId)) {
            return;
        }
        if (!userId.equals(delegatorId)) {
            throw new ServiceException("无权操作他人的委托配置");
        }
    }

    private void normalizeForSave(WfUserDelegate delegate) {
        if (delegate == null) {
            throw new ServiceException("request body is required");
        }
        if (delegate.getDelegatorId() == null || delegate.getDelegatorId() <= 0) {
            throw new ServiceException("delegatorId is required");
        }
        if (delegate.getDelegateToId() == null || delegate.getDelegateToId() <= 0) {
            throw new ServiceException("delegateToId is required");
        }
        if (delegate.getDelegatorId().equals(delegate.getDelegateToId())) {
            throw new ServiceException("delegator and delegateTo cannot be same");
        }
        if (delegate.getStartTime() == null || delegate.getEndTime() == null) {
            throw new ServiceException("startTime and endTime are required");
        }
        if (delegate.getStartTime().after(delegate.getEndTime())) {
            throw new ServiceException("startTime must be before or equal to endTime");
        }

        String processDefKey = StringUtils.trim(delegate.getProcessDefKey());
        if (StringUtils.isEmpty(processDefKey)) {
            delegate.setProcessDefKey(null);
        } else {
            delegate.setProcessDefKey(StringUtils.substring(processDefKey, 0, 64));
        }

        String enabled = StringUtils.trim(delegate.getEnabled());
        if (StringUtils.isEmpty(enabled)) {
            enabled = WfConstants.DELEGATE_ENABLED;
        }
        if (!WfConstants.DELEGATE_DISABLED.equals(enabled) && !WfConstants.DELEGATE_ENABLED.equals(enabled)) {
            throw new ServiceException("enabled must be 0 or 1");
        }
        delegate.setEnabled(enabled);

        String remark = StringUtils.trim(delegate.getRemark());
        if (StringUtils.isEmpty(remark)) {
            delegate.setRemark(null);
        } else {
            delegate.setRemark(StringUtils.substring(remark, 0, 500));
        }
    }

    private void validateOverlap(WfUserDelegate delegate, Long excludeId) {
        if (!WfConstants.DELEGATE_ENABLED.equals(delegate.getEnabled())) {
            return;
        }
        int overlap = wfUserDelegateMapper.countOverlap(delegate.getDelegatorId(), delegate.getProcessDefKey(),
                delegate.getStartTime(), delegate.getEndTime(), excludeId);
        if (overlap > 0) {
            throw new ServiceException("委托时间范围与已有启用配置冲突");
        }
    }
}

