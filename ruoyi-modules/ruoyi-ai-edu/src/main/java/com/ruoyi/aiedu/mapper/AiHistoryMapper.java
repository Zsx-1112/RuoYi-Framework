package com.ruoyi.aiedu.mapper;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.aiedu.domain.dto.AiHistoryRowDTO;
import com.ruoyi.aiedu.domain.dto.AiMonthlyUsageDTO;

/**
 * 历史记录聚合Mapper。
 *
 * @author ruoyi
 */
public interface AiHistoryMapper {

    /**
     * 统计用户三类历史记录总数（单SQL）。
     *
     * @param userId 用户ID
     * @return 总条数
     */
    Long countMixed(@Param("userId") Long userId);

    /**
     * 三表 union all 混合分页查询（单SQL）。
     *
     * @param userId   用户ID
     * @param offset   偏移量
     * @param pageSize 每页条数
     * @return 按创建时间倒序的分页行
     */
    List<AiHistoryRowDTO> selectMixedPage(@Param("userId") Long userId,
                                          @Param("offset") Integer offset,
                                          @Param("pageSize") Integer pageSize);

    /**
     * 三表 union all 混合取最新N条（单SQL，替代三表各查N条后内存合并）。
     *
     * @param userId 用户ID
     * @param limit  返回条数上限
     * @return 按创建时间倒序的最新记录
     */
    List<AiHistoryRowDTO> selectRecentMixed(@Param("userId") Long userId, @Param("limit") int limit);

    /**
     * 统计用户本月三类记录数（单SQL，替代三次 countCurrentMonth）。
     *
     * @param userId    用户ID
     * @param beginTime 统计区间开始
     * @param endTime   统计区间结束
     * @return 各类型计数
     */
    AiMonthlyUsageDTO countMonthlyUsage(@Param("userId") Long userId,
                                        @Param("beginTime") Date beginTime,
                                        @Param("endTime") Date endTime);
}
