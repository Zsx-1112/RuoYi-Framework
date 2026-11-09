package com.ruoyi.aiedu.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 学生加入班级参数（用邀请码）。
 *
 * @author ruoyi
 */
public class AiClassJoinDTO {

    @NotBlank(message = "邀请码不能为空")
    @Pattern(regexp = "^[A-Za-z0-9]{6,8}$", message = "邀请码格式不正确")
    private String inviteCode;

    public String getInviteCode() {
        return inviteCode;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }
}
