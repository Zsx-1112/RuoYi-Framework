package com.ruoyi.common.elasticsearch.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.stereotype.Component;

/**
 * Elasticsearch工具服务
 *
 * @author ruoyi
 */
@Component
@ConditionalOnProperty(prefix = "ruoyi.elasticsearch", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ElasticsearchService {

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    /**
     * 创建索引
     *
     * @param clazz 文档类型（通过@Document注解获取索引名）
     */
    public boolean createIndex(Class<?> clazz) {
        IndexOperations indexOps = elasticsearchOperations.indexOps(clazz);
        if (indexOps.exists()) {
            return false;
        }
        indexOps.create();
        return true;
    }

    /**
     * 删除索引
     *
     * @param clazz 文档类型
     */
    public boolean deleteIndex(Class<?> clazz) {
        return elasticsearchOperations.indexOps(clazz).delete();
    }

    /**
     * 索引是否存在
     *
     * @param clazz 文档类型
     */
    public boolean indexExists(Class<?> clazz) {
        return elasticsearchOperations.indexOps(clazz).exists();
    }

    /**
     * 通过ID获取文档
     *
     * @param clazz 文档类型
     * @param id    文档ID
     */
    public <T> T getById(Class<T> clazz, String id) {
        return elasticsearchOperations.get(id, clazz);
    }

    /**
     * 删除文档
     *
     * @param clazz 文档类型
     * @param id    文档ID
     */
    public <T> boolean deleteById(Class<T> clazz, String id) {
        String result = elasticsearchOperations.delete(id, clazz);
        return result != null;
    }

    /**
     * 执行搜索查询
     *
     * @param query 查询对象
     * @param clazz 文档类型
     */
    public <T> SearchHits<T> search(CriteriaQuery query, Class<T> clazz) {
        return elasticsearchOperations.search(query, clazz);
    }

    /**
     * 获取ElasticsearchOperations实例
     */
    public ElasticsearchOperations getOperations() {
        return elasticsearchOperations;
    }
}
