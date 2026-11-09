package com.ruoyi.system.es.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import com.ruoyi.system.es.domain.SysOperLogEs;

/**
 * 操作日志ES仓储接口
 *
 * @author ruoyi
 */
public interface SysOperLogEsRepository extends ElasticsearchRepository<SysOperLogEs, Long> {

    /**
     * 根据操作时间范围查询
     */
    List<SysOperLogEs> findByOperTimeBetween(Date startTime, Date endTime);

    /**
     * 根据操作人查询
     */
    List<SysOperLogEs> findByOperName(String operName);

    /**
     * 根据状态查询
     */
    List<SysOperLogEs> findByStatus(Integer status);

    /**
     * 根据业务类型查询
     */
    List<SysOperLogEs> findByBusinessType(Integer businessType);
}
