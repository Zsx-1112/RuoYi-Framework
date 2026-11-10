package com.ruoyi.aiedu.mapper;

import com.ruoyi.aiedu.domain.AiParentStudent;

import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface AiParentStudentMapper {
    AiParentStudent selectById(@Param("id") Long id);

    /**
     * 查询已生效（status=1）的绑定关系。
     * <p>所有可见性判定都走这里，待确认/已拒绝的申请不会授予任何数据权限。</p>
     */
    AiParentStudent selectByParentAndStudent(@Param("parentUserId") Long parentUserId, @Param("studentUserId") Long studentUserId);

    /**
     * 查询任意状态的绑定关系（含待确认、已拒绝），仅用于重复申请判断与状态流转。
     */
    AiParentStudent selectAnyByParentAndStudent(@Param("parentUserId") Long parentUserId, @Param("studentUserId") Long studentUserId);

    List<AiParentStudent> selectByParent(Long parentUserId);

    List<AiParentStudent> selectByStudent(Long studentUserId);

    List<AiParentStudent> selectByClassId(Long classId);

    List<Long> selectParentIdsByStudent(Long studentUserId);

    /**
     * 家长已生效的孩子列表，附带学生昵称与所在班级名。
     */
    List<AiParentStudent> selectActiveChildren(@Param("parentUserId") Long parentUserId);

    /**
     * 学生视角：等待本人（或本人班级教师）确认的绑定申请。
     */
    List<AiParentStudent> selectPendingForStudent(@Param("studentUserId") Long studentUserId);

    /**
     * 教师视角：自己班级学生待确认的绑定申请。
     */
    List<AiParentStudent> selectPendingByTeacher(@Param("teacherUserId") Long teacherUserId);

    int insertParentStudent(AiParentStudent record);

    /**
     * 更新绑定状态（确认/拒绝/重新申请）。
     */
    int updateStatus(@Param("id") Long id,
                     @Param("status") Integer status,
                     @Param("applyUserId") Long applyUserId,
                     @Param("confirmBy") String confirmBy,
                     @Param("confirmTime") Date confirmTime,
                     @Param("updateBy") String updateBy);

    int deleteParentStudent(Long id);

    /**
     * 校验用户是否存在（家长/学生绑定前置校验）。
     */
    int countSysUser(@Param("userId") Long userId);

    /**
     * 按手机号查找可用的学生账号。
     */
    Long selectUserIdByPhone(@Param("phone") String phone);

    /**
     * 统计家长是否与某班级中的在班学生存在关联。
     */
    int countByParentAndClass(@Param("parentUserId") Long parentUserId,
                              @Param("classId") Long classId);
}
