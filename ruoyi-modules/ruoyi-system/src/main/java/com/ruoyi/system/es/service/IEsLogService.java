package com.ruoyi.system.es.service;

import java.util.List;

import com.ruoyi.system.api.domain.SysOperLog;
import com.ruoyi.system.api.domain.SysLogininfor;

/**
 * ES日志服务接口
 *
 * @author ruoyi
 */
public interface IEsLogService {

    /**
     * 保存操作日志到ES
     */
    void saveOperLog(SysOperLog operLog);

    /**
     * 批量保存操作日志到ES
     */
    void batchSaveOperLog(List<SysOperLog> operLogs);

    /**
     * 保存登录日志到ES
     */
    void saveLogininfor(SysLogininfor logininfor);

    /**
     * 批量保存登录日志到ES
     */
    void batchSaveLogininfor(List<SysLogininfor> logininfors);

    /**
     * 根据ID删除操作日志
     */
    void deleteOperLogByIds(Long[] operIds);

    /**
     * 根据ID删除登录日志
     */
    void deleteLogininforByIds(Long[] infoIds);

    /**
     * 清空操作日志
     */
    void cleanOperLog();

    /**
     * 清空登录日志
     */
    void cleanLogininfor();
}
