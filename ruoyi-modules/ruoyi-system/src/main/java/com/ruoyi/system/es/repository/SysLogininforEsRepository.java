package com.ruoyi.system.es.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import com.ruoyi.system.es.domain.SysLogininforEs;

/**
 * 登录日志ES仓储接口
 *
 * @author ruoyi
 */
public interface SysLogininforEsRepository extends ElasticsearchRepository<SysLogininforEs, Long> {

    /**
     * 根据访问时间范围查询
     */
    List<SysLogininforEs> findByAccessTimeBetween(Date startTime, Date endTime);

    /**
     * 根据用户名查询
     */
    List<SysLogininforEs> findByUserName(String userName);

    /**
     * 根据状态查询
     */
    List<SysLogininforEs> findByStatus(Integer status);
}
