package com.ruoyi.aiedu.service;

import java.util.List;

import com.ruoyi.aiedu.domain.AiUserQuotaSnapshot;

public interface IAiAdminQuotaService {
    List<AiUserQuotaSnapshot> selectAllSnapshots(AiUserQuotaSnapshot snapshot);

    int adjustQuota(Long snapshotId, Integer newTotal, String username);
}
