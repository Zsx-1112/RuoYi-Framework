package com.ruoyi.aiedu.domain.dto;

public class AiQuotaAdjustDTO {
    private Long snapshotId;
    private Integer newTotal;

    public Long getSnapshotId() {
        return snapshotId;
    }

    public void setSnapshotId(Long snapshotId) {
        this.snapshotId = snapshotId;
    }

    public Integer getNewTotal() {
        return newTotal;
    }

    public void setNewTotal(Integer newTotal) {
        this.newTotal = newTotal;
    }
}
