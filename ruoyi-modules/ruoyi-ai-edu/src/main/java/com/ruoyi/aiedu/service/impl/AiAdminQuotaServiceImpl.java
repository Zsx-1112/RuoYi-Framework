package com.ruoyi.aiedu.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ruoyi.aiedu.domain.AiUserQuotaSnapshot;
import com.ruoyi.aiedu.mapper.AiUserQuotaSnapshotMapper;
import com.ruoyi.aiedu.service.IAiAdminQuotaService;
import com.ruoyi.common.core.utils.DateUtils;

@Service
public class AiAdminQuotaServiceImpl implements IAiAdminQuotaService {

    @Autowired
    private AiUserQuotaSnapshotMapper aiUserQuotaSnapshotMapper;

    @Override
    public List<AiUserQuotaSnapshot> selectAllSnapshots(AiUserQuotaSnapshot snapshot) {
        return aiUserQuotaSnapshotMapper.selectAllSnapshots(snapshot);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int adjustQuota(Long snapshotId, Integer newTotal, String username) {
        AiUserQuotaSnapshot snap = new AiUserQuotaSnapshot();
        snap.setSnapshotId(snapshotId);
        snap.setQuotaTotal(newTotal);
        snap.setUpdateBy(username);
        snap.setUpdateTime(DateUtils.getNowDate());
        return aiUserQuotaSnapshotMapper.updateSnapshotTotal(snapshotId, newTotal, newTotal, username, DateUtils.getNowDate());
    }
}
