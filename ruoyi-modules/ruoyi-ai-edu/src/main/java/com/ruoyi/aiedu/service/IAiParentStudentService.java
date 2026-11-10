package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.AiParentStudent;

import java.util.List;

public interface IAiParentStudentService {
    List<AiParentStudent> selectByParent(Long parentUserId);

    List<AiParentStudent> selectByStudent(Long studentUserId);

    List<AiParentStudent> selectByClassId(Long classId);

    List<Long> selectParentIdsByStudent(Long studentUserId);

    int bindRelation(AiParentStudent record);

    int unbindRelation(Long id);

    /**
     * 家长视角：自己已生效的孩子列表（含学生昵称与所在班级）。
     */
    List<AiParentStudent> selectMyChildren();

    /**
     * 家长提交绑定申请。
     * <p>申请人不能是在班学生（避免学生之间互相绑定），学生必须存在且已在某个班级中。
     * 提交后为待确认状态，需学生本人或学生所在班级教师确认后才生效。</p>
     *
     * @param parentUserId 申请人
     * @param studentPhone 学生手机号
     * @param relation     关系（父亲/母亲/其他）
     * @return 影响行数
     */
    int apply(Long parentUserId, String studentPhone, String relation);

    /**
     * 学生视角：等待自己确认的绑定申请。
     */
    List<AiParentStudent> selectMyPending();

    /**
     * 教师视角：自己班级学生待确认的绑定申请。
     */
    List<AiParentStudent> selectClassPending();

    /**
     * 确认绑定申请：仅学生本人、学生所在班级教师或管理员可操作。
     */
    int confirm(Long userId, String username, Long id);

    /**
     * 拒绝绑定申请：权限同 {@link #confirm(Long, String, Long)}。
     */
    int reject(Long userId, String username, Long id);
}
