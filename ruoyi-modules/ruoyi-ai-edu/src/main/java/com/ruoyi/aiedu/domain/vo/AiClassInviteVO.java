package com.ruoyi.aiedu.domain.vo;

/**
 * 班级邀请二维码信息。
 *
 * @author ruoyi
 */
public class AiClassInviteVO {
    /**
     * 班级ID
     */
    private Long classId;
    /**
     * 班级名称
     */
    private String className;
    /**
     * 8 位邀请码（手输用）
     */
    private String inviteCode;
    /**
     * 二维码内嵌的完整 URL（学生扫码直接进入加入页）
     */
    private String inviteUrl;
    /**
     * 二维码 PNG 图片，Base64 编码（前端可直接 <img :src="data:image/png;base64,..."> 展示）
     */
    private String qrCodeBase64;
    /**
     * 二维码 MIME 类型，便于未来扩展 svg/jpeg
     */
    private String mimeType;

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }

    public String getInviteUrl() {
        return inviteUrl;
    }

    public void setInviteUrl(String inviteUrl) {
        this.inviteUrl = inviteUrl;
    }

    public String getQrCodeBase64() {
        return qrCodeBase64;
    }

    public void setQrCodeBase64(String qrCodeBase64) {
        this.qrCodeBase64 = qrCodeBase64;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }
}
