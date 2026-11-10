package com.ruoyi.aiedu.domain;

import java.math.BigDecimal;
import java.util.Date;

/**
 * AI 课时包。
 *
 * <p>课时包是面向班级的课时商品：家长/学生购买后，
 * 支付成功时把 {@code lessonCount} 直接充入「该学生在指定班级」的课时账户，
 * 与会员套餐的额度体系完全独立。</p>
 *
 * @author ruoyi
 */
public class AiLessonPackage {
    /** 上架 */
    public static final String STATUS_ON = "0";
    /** 下架 */
    public static final String STATUS_OFF = "1";

    private Long packageId;
    private String packageName;
    private Integer lessonCount;
    private BigDecimal priceAmount;
    private String description;
    private String status;
    private Integer sortNo;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;

    public Long getPackageId() {
        return packageId;
    }

    public void setPackageId(Long packageId) {
        this.packageId = packageId;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public Integer getLessonCount() {
        return lessonCount;
    }

    public void setLessonCount(Integer lessonCount) {
        this.lessonCount = lessonCount;
    }

    public BigDecimal getPriceAmount() {
        return priceAmount;
    }

    public void setPriceAmount(BigDecimal priceAmount) {
        this.priceAmount = priceAmount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getSortNo() {
        return sortNo;
    }

    public void setSortNo(Integer sortNo) {
        this.sortNo = sortNo;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
