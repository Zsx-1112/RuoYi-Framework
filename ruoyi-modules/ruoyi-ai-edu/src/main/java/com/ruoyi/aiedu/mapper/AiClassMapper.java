package com.ruoyi.aiedu.mapper;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.aiedu.domain.AiClass;

/**
 * 班级 Mapper。
 *
 * @author ruoyi
 */
public interface AiClassMapper {
    AiClass selectByClassId(@Param("classId") Long classId);

    AiClass selectByInviteCode(@Param("inviteCode") String inviteCode);

    List<AiClass> selectByTeacherUserId(@Param("teacherUserId") Long teacherUserId);

    /**
     * 批量查询多个班级。
     *
     * @param classIds 班级ID列表
     * @return 班级实体列表
     */
    List<AiClass> selectByClassIds(@Param("classIds") List<Long> classIds);

    int insertAiClass(AiClass aiClass);

    int updateStatus(@Param("classId") Long classId, @Param("status") Integer status,
                     @Param("updateBy") String updateBy, @Param("updateTime") Date updateTime);

    int updateClass(@Param("classId") Long classId, @Param("className") String className,
                    @Param("grade") String grade, @Param("subject") String subject,
                    @Param("remark") String remark,
                    @Param("updateBy") String updateBy, @Param("updateTime") Date updateTime);

    int updateInviteCode(@Param("classId") Long classId, @Param("inviteCode") String inviteCode,
                         @Param("updateTime") Date updateTime);

    int updateInviteExpireAt(@Param("classId") Long classId, @Param("inviteExpireAt") Date inviteExpireAt,
                             @Param("updateTime") Date updateTime);
}
