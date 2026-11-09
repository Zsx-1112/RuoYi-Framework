package com.ruoyi.aiedu.service;

/**
 * 班级邀请二维码服务。
 *
 * @author ruoyi
 */
public interface IAiClassInviteService {

    /**
     * 生成班级邀请二维码。
     *
     * <p>流程：
     * <ol>
     *   <li>校验当前用户是班级教师</li>
     *   <li>拼接学生扫码后的加入 URL</li>
     *   <li>ZXing 生成 PNG，返回 Base64</li>
     * </ol>
     *
     * @param teacherUserId 教师用户ID
     * @param classId       班级ID
     * @param width         二维码宽度（px），范围 120-800
     * @return 邀请信息（含 URL、邀请码、Base64 PNG）
     */
    com.ruoyi.aiedu.domain.vo.AiClassInviteVO buildInvite(Long teacherUserId, Long classId, int width);
}
