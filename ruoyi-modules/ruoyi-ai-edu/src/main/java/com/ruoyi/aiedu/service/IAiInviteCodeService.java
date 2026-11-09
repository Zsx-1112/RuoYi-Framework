package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.vo.AiClassVO;

/**
 * 邀请码生命周期服务。
 *
 * <p>设计：
 * <ul>
 *   <li>不修改数据库 schema（{@code ai_edu_class.invite_code} 永久保留）</li>
 *   <li>用 Redis 维护一张"邀请码 → 失效时间戳"映射</li>
 *   <li>教师可在管理页调整有效期；解散班级 = 永久失效</li>
 * </ul>
 *
 * @author ruoyi
 */
public interface IAiInviteCodeService {

    /**
     * 查询邀请码是否仍然有效。
     *
     * <p>判定顺序：班级状态 → Redis 失效时间 → 数据库字段
     */
    boolean isCodeValid(String inviteCode);

    /**
     * 设置或更新邀请码失效时间。
     *
     * @param teacherUserId 调用方教师 ID（必须等于班级所属教师）
     * @param classId       班级 ID
     * @param expireAt      失效时间（绝对时间），null = 永久
     * @return 班级基础信息（含 inviteCode）
     */
    AiClassVO setExpireTime(Long teacherUserId, Long classId, java.util.Date expireAt);

    /**
     * 失效某班级全部邀请码（解散班级时调用）。
     */
    void invalidateClass(Long classId, String inviteCode);
}
