package com.ruoyi.aiedu.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.aiedu.domain.AiClassMember;

/**
 * 班级成员 Mapper。
 *
 * @author ruoyi
 */
public interface AiClassMemberMapper {
    AiClassMember selectByClassAndStudent(@Param("classId") Long classId, @Param("studentUserId") Long studentUserId);

    List<AiClassMember> selectActiveByClassId(@Param("classId") Long classId);

    List<com.ruoyi.aiedu.domain.vo.AiClassMemberVO> selectActiveByClassIdWithNickname(@Param("classId") Long classId);

    List<AiClassMember> selectByClassId(@Param("classId") Long classId);

    /**
     * 批量查询多个班级的成员（含已退出，用于学情统计）。
     *
     * @param classIds 班级ID列表
     * @return 成员列表
     */
    List<AiClassMember> selectByClassIds(@Param("classIds") List<Long> classIds);

    List<AiClassMember> selectActiveByStudentUserId(@Param("studentUserId") Long studentUserId);

    int countActiveByClassId(@Param("classId") Long classId);

    /**
     * 批量统计多个班级的活跃成员数。
     *
     * @param classIds 班级ID列表
     * @return 每行包含 classId、memberCount
     */
    List<Map<String, Object>> countActiveByClassIds(@Param("classIds") List<Long> classIds);

    int insertAiClassMember(AiClassMember member);

    int updateStatusByClassAndStudent(@Param("classId") Long classId, @Param("studentUserId") Long studentUserId,
                                      @Param("status") Integer status);

    /**
     * 班级解散时批量退班（status 置 0），避免解散后学生仍能签到/看作业。
     */
    int deactivateByClassId(@Param("classId") Long classId, @Param("updateBy") String updateBy);

    Map<String, Object> selectMemberStats(@Param("studentUserId") Long studentUserId, @Param("classId") Long classId);

    /**
     * 原子扣减一节课时（剩余课时不足时影响 0 行）。
     */
    int deductLessonAtomic(@Param("studentUserId") Long studentUserId, @Param("classId") Long classId);

    /**
     * 原子退还一节课时（已用课时为 0 时影响 0 行，防止出现负数）。
     */
    int refundLessonAtomic(@Param("studentUserId") Long studentUserId, @Param("classId") Long classId);

    /**
     * 原子调整课时总量与剩余课时（正数充值、负数扣减）。
     *
     * @param classId       班级ID
     * @param studentUserId 学生ID
     * @param changeLessons 变更课时
     * @param updateBy      操作人
     * @return 影响行数，0 表示成员不存在/不在班/课时不足
     */
    int adjustLessonAtomic(@Param("classId") Long classId,
                           @Param("studentUserId") Long studentUserId,
                           @Param("changeLessons") Integer changeLessons,
                           @Param("updateBy") String updateBy);

    /**
     * 交易驱动的课时调整（购课入账 / 退款回冲）。
     *
     * <p>与 {@link #adjustLessonAtomic} 的差别：不要求成员仍在班（status=1）。
     * 学生下单后、支付前退出班级时，钱已经收了，课时必须如实落在他的账户上，
     * 否则只能人工补账；余额约束仍然保留，防止扣成负数。</p>
     *
     * @param classId       班级ID
     * @param studentUserId 学生ID
     * @param changeLessons 变更课时
     * @param updateBy      操作人
     * @return 影响行数，0 表示成员记录不存在或余额不足
     */
    int tradeAdjustAtomic(@Param("classId") Long classId,
                          @Param("studentUserId") Long studentUserId,
                          @Param("changeLessons") Integer changeLessons,
                          @Param("updateBy") String updateBy);
}
