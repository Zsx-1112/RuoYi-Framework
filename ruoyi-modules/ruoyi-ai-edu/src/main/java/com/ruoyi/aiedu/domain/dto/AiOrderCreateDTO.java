package com.ruoyi.aiedu.domain.dto;

/**
 * AI 订单创建参数。
 *
 * <p>同一套下单接口承载两类商品：</p>
 * <ul>
 *   <li>会员套餐：{@code itemType=MEMBERSHIP}（缺省值），{@code planCode} 必填；</li>
 *   <li>课时包：{@code itemType=LESSON_PACKAGE}，{@code packageId + classId} 必填，
 *       {@code studentUserId} 为空时默认为下单人（家长代买时传孩子的用户ID）。</li>
 * </ul>
 *
 * @author ruoyi
 */
public class AiOrderCreateDTO {
    /** 商品类型，缺省为会员套餐 */
    private String itemType;

    /** 会员套餐编码（会员订单必填） */
    private String planCode;

    /** 课时包ID（课时包订单必填） */
    private Long packageId;

    /** 课时入账班级（课时包订单必填） */
    private Long classId;

    /** 课时归属学生（课时包订单，缺省为下单人） */
    private Long studentUserId;

    private String sourceScene;

    private String returnPath;

    private String payChannel;

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    public Long getPackageId() {
        return packageId;
    }

    public void setPackageId(Long packageId) {
        this.packageId = packageId;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public Long getStudentUserId() {
        return studentUserId;
    }

    public void setStudentUserId(Long studentUserId) {
        this.studentUserId = studentUserId;
    }

    public String getPayChannel() {
        return payChannel;
    }

    public void setPayChannel(String payChannel) {
        this.payChannel = payChannel;
    }

    public String getPlanCode() {
        return planCode;
    }

    public void setPlanCode(String planCode) {
        this.planCode = planCode;
    }

    public String getSourceScene() {
        return sourceScene;
    }

    public void setSourceScene(String sourceScene) {
        this.sourceScene = sourceScene;
    }

    public String getReturnPath() {
        return returnPath;
    }

    public void setReturnPath(String returnPath) {
        this.returnPath = returnPath;
    }
}
