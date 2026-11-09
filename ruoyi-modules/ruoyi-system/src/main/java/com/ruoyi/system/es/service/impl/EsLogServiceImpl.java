package com.ruoyi.system.es.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import com.ruoyi.system.api.domain.SysOperLog;
import com.ruoyi.system.api.domain.SysLogininfor;
import com.ruoyi.system.es.domain.SysOperLogEs;
import com.ruoyi.system.es.domain.SysLogininforEs;
import com.ruoyi.system.es.repository.SysOperLogEsRepository;
import com.ruoyi.system.es.repository.SysLogininforEsRepository;
import com.ruoyi.system.es.service.IEsLogService;

/**
 * ES日志服务实现
 *
 * <p>所有写入方法都在 esLogExecutor 线程池异步执行：
 * MySQL 仍是日志的唯一数据源，ES 只承担检索，写入失败或超时不影响业务接口。</p>
 *
 * @author ruoyi
 */
@Service
public class EsLogServiceImpl implements IEsLogService {

    private static final Logger log = LoggerFactory.getLogger(EsLogServiceImpl.class);

    @Autowired
    private SysOperLogEsRepository operLogEsRepository;

    @Autowired
    private SysLogininforEsRepository logininforEsRepository;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    @Override
    @Async("esLogExecutor")
    public void saveOperLog(SysOperLog operLog) {
        try {
            SysOperLogEs esDoc = convertToOperLogEs(operLog);
            operLogEsRepository.save(esDoc);
        } catch (Exception e) {
            log.error("保存操作日志到ES失败: {}", e.getMessage(), e);
        }
    }

    @Override
    @Async("esLogExecutor")
    public void batchSaveOperLog(List<SysOperLog> operLogs) {
        try {
            List<SysOperLogEs> esDocs = new ArrayList<>();
            for (SysOperLog operLog : operLogs) {
                esDocs.add(convertToOperLogEs(operLog));
            }
            if (!esDocs.isEmpty()) {
                operLogEsRepository.saveAll(esDocs);
            }
        } catch (Exception e) {
            log.error("批量保存操作日志到ES失败: {}", e.getMessage(), e);
        }
    }

    @Override
    @Async("esLogExecutor")
    public void saveLogininfor(SysLogininfor logininfor) {
        try {
            SysLogininforEs esDoc = convertToLogininforEs(logininfor);
            logininforEsRepository.save(esDoc);
        } catch (Exception e) {
            log.error("保存登录日志到ES失败: {}", e.getMessage(), e);
        }
    }

    @Override
    @Async("esLogExecutor")
    public void batchSaveLogininfor(List<SysLogininfor> logininfors) {
        try {
            List<SysLogininforEs> esDocs = new ArrayList<>();
            for (SysLogininfor logininfor : logininfors) {
                esDocs.add(convertToLogininforEs(logininfor));
            }
            if (!esDocs.isEmpty()) {
                logininforEsRepository.saveAll(esDocs);
            }
        } catch (Exception e) {
            log.error("批量保存登录日志到ES失败: {}", e.getMessage(), e);
        }
    }

    @Override
    public void deleteOperLogByIds(Long[] operIds) {
        try {
            for (Long operId : operIds) {
                operLogEsRepository.deleteById(operId);
            }
        } catch (Exception e) {
            log.error("从ES删除操作日志失败: {}", e.getMessage(), e);
        }
    }

    @Override
    public void deleteLogininforByIds(Long[] infoIds) {
        try {
            for (Long infoId : infoIds) {
                logininforEsRepository.deleteById(infoId);
            }
        } catch (Exception e) {
            log.error("从ES删除登录日志失败: {}", e.getMessage(), e);
        }
    }

    @Override
    public void cleanOperLog() {
        try {
            IndexOperations indexOps = elasticsearchOperations.indexOps(SysOperLogEs.class);
            if (indexOps.exists()) {
                indexOps.delete();
                indexOps.create();
            }
        } catch (Exception e) {
            log.error("清空ES操作日志索引失败: {}", e.getMessage(), e);
        }
    }

    @Override
    public void cleanLogininfor() {
        try {
            IndexOperations indexOps = elasticsearchOperations.indexOps(SysLogininforEs.class);
            if (indexOps.exists()) {
                indexOps.delete();
                indexOps.create();
            }
        } catch (Exception e) {
            log.error("清空ES登录日志索引失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 转换操作日志为ES文档
     */
    private SysOperLogEs convertToOperLogEs(SysOperLog operLog) {
        SysOperLogEs esDoc = new SysOperLogEs();
        esDoc.setOperId(operLog.getOperId());
        esDoc.setTitle(operLog.getTitle());
        esDoc.setBusinessType(operLog.getBusinessType());
        esDoc.setMethod(operLog.getMethod());
        esDoc.setRequestMethod(operLog.getRequestMethod());
        esDoc.setOperatorType(operLog.getOperatorType());
        esDoc.setOperName(operLog.getOperName());
        esDoc.setDeptName(operLog.getDeptName());
        esDoc.setOperUrl(operLog.getOperUrl());
        esDoc.setOperIp(operLog.getOperIp());
        esDoc.setOperParam(operLog.getOperParam());
        esDoc.setJsonResult(operLog.getJsonResult());
        esDoc.setStatus(operLog.getStatus());
        esDoc.setErrorMsg(operLog.getErrorMsg());
        esDoc.setOperTime(operLog.getOperTime());
        esDoc.setCostTime(operLog.getCostTime());
        return esDoc;
    }

    /**
     * 转换登录日志为ES文档
     */
    private SysLogininforEs convertToLogininforEs(SysLogininfor logininfor) {
        SysLogininforEs esDoc = new SysLogininforEs();
        esDoc.setInfoId(logininfor.getInfoId());
        esDoc.setUserName(logininfor.getUserName());
        esDoc.setIpaddr(logininfor.getIpaddr());
        esDoc.setStatus(Integer.valueOf(logininfor.getStatus()));
        esDoc.setMsg(logininfor.getMsg());
        esDoc.setAccessTime(logininfor.getAccessTime());
        return esDoc;
    }
}
