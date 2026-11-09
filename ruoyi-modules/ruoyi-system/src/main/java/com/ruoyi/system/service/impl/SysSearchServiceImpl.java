package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.stereotype.Service;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.system.es.domain.SysOperLogEs;
import com.ruoyi.system.es.domain.SysLogininforEs;
import com.ruoyi.system.es.domain.SearchResult;
import com.ruoyi.system.service.ISysSearchService;

/**
 * 全局搜索服务实现
 *
 * @author ruoyi
 */
@Service
public class SysSearchServiceImpl implements ISysSearchService {

    private static final Logger log = LoggerFactory.getLogger(SysSearchServiceImpl.class);

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    @Override
    public AjaxResult search(String keyword, String type, int pageNum, int pageSize) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return AjaxResult.error("搜索关键词不能为空");
        }

        List<SearchResult> results = new ArrayList<>();
        String searchType = (type != null && !type.isEmpty()) ? type : "all";

        try {
            PageRequest pageRequest = PageRequest.of(pageNum - 1, pageSize);

            switch (searchType.toLowerCase()) {
                case "log":
                    results.add(searchOperLog(keyword, pageRequest));
                    break;
                case "login":
                    results.add(searchLogininfor(keyword, pageRequest));
                    break;
                case "all":
                default:
                    // 搜索操作日志
                    SearchResult operLogResult = searchOperLog(keyword, pageRequest);
                    if (operLogResult.getTotal() > 0) {
                        results.add(operLogResult);
                    }
                    // 搜索登录日志
                    SearchResult loginResult = searchLogininfor(keyword, pageRequest);
                    if (loginResult.getTotal() > 0) {
                        results.add(loginResult);
                    }
                    break;
            }

            return AjaxResult.success("搜索完成", results);
        } catch (Exception e) {
            log.error("搜索失败: {}", e.getMessage(), e);
            return AjaxResult.error("搜索失败: " + e.getMessage());
        }
    }

    /**
     * 搜索操作日志
     */
    private SearchResult searchOperLog(String keyword, PageRequest pageRequest) {
        try {
            Criteria criteria = new Criteria("title").matches(keyword)
                    .or("operName").matches(keyword)
                    .or("operParam").matches(keyword)
                    .or("errorMsg").matches(keyword);

            CriteriaQuery query = new CriteriaQuery(criteria, pageRequest);
            SearchHits<SysOperLogEs> searchHits = elasticsearchOperations.search(
                    query, SysOperLogEs.class);

            List<Object> records = searchHits.getSearchHits().stream()
                    .map(SearchHit::getContent)
                    .collect(java.util.stream.Collectors.toList());

            return new SearchResult("log", searchHits.getTotalHits(), records);
        } catch (Exception e) {
            log.warn("搜索操作日志失败: {}", e.getMessage());
            return new SearchResult("log", 0, new ArrayList<>());
        }
    }

    /**
     * 搜索登录日志
     */
    private SearchResult searchLogininfor(String keyword, PageRequest pageRequest) {
        try {
            Criteria criteria = new Criteria("userName").matches(keyword)
                    .or("msg").matches(keyword)
                    .or("ipaddr").matches(keyword);

            CriteriaQuery query = new CriteriaQuery(criteria, pageRequest);
            SearchHits<SysLogininforEs> searchHits = elasticsearchOperations.search(
                    query, SysLogininforEs.class);

            List<Object> records = searchHits.getSearchHits().stream()
                    .map(SearchHit::getContent)
                    .collect(java.util.stream.Collectors.toList());

            return new SearchResult("login", searchHits.getTotalHits(), records);
        } catch (Exception e) {
            log.warn("搜索登录日志失败: {}", e.getMessage());
            return new SearchResult("login", 0, new ArrayList<>());
        }
    }
}
