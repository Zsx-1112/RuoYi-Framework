package com.ruoyi.aiedu.mapper;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.aiedu.domain.AiUserQuotaSnapshot;

/**
 * AI额度快照Mapper。
 *
 * @author ruoyi
 */
public interface AiUserQuotaSnapshotMapper {
    AiUserQuotaSnapshot selectLatestByUserAndType(@Param("userId") Long userId, @Param("quotaType") String quotaType,
                                                  @Param("currentTime") Date currentTime);

    int insertAiUserQuotaSnapshot(AiUserQuotaSnapshot snapshot);

    int updateSnapshotUsage(@Param("snapshotId") Long snapshotId, @Param("usedCount") Integer usedCount,
                            @Param("remainCount") Integer remainCount, @Param("lastConsumeTime") Date lastConsumeTime,
                            @Param("updateBy") String updateBy, @Param("updateTime") Date updateTime);

    int updateSnapshotTotal(@Param("snapshotId") Long snapshotId, @Param("quotaTotal") Integer quotaTotal,
                            @Param("remainCount") Integer remainCount, @Param("updateBy") String updateBy,
                            @Param("updateTime") Date updateTime);

    /**
     * 调整额度总量，并在 SQL 内按已用次数重算剩余额度。
     * <p>管理员调整总量时不能重置 used_count，否则已用次数会被“清零”。</p>
     */
    int updateSnapshotTotalKeepingUsed(@Param("snapshotId") Long snapshotId,
                                       @Param("quotaTotal") Integer quotaTotal,
                                       @Param("updateBy") String updateBy,
                                       @Param("updateTime") Date updateTime);

    /**
     * 原子扣减配额：在SQL层保证仅当remainCount > 0时才扣减，返回受影响行数。
     */
    int consumeQuotaAtomic(@Param("snapshotId") Long snapshotId, @Param("usedCount") Integer usedCount,
                           @Param("lastConsumeTime") Date lastConsumeTime,
                           @Param("updateBy") String updateBy, @Param("updateTime") Date updateTime);

    List<AiUserQuotaSnapshot> selectLatestByUser(@Param("userId") Long userId, @Param("currentTime") Date currentTime);

    List<AiUserQuotaSnapshot> selectAllSnapshots(AiUserQuotaSnapshot snapshot);
}
