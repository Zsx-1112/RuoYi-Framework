package com.ruoyi.system.service;

import com.ruoyi.common.core.web.domain.AjaxResult;

/**
 * 全局搜索服务接口
 *
 * @author ruoyi
 */
public interface ISysSearchService {

    /**
     * 全局搜索
     *
     * @param keyword  搜索关键词
     * @param type     搜索类型: all, log, login, notice, user, workflow
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @return 搜索结果
     */
    AjaxResult search(String keyword, String type, int pageNum, int pageSize);
}
