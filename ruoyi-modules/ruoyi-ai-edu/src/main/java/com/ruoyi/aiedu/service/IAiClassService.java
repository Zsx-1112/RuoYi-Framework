package com.ruoyi.aiedu.service;

import java.util.List;

import com.ruoyi.aiedu.domain.dto.AiClassCreateDTO;
import com.ruoyi.aiedu.domain.dto.AiClassJoinDTO;
import com.ruoyi.aiedu.domain.dto.AiClassUpdateDTO;
import com.ruoyi.aiedu.domain.vo.AiClassMemberVO;
import com.ruoyi.aiedu.domain.vo.AiClassVO;

/**
 * 班级管理服务。
 *
 * @author ruoyi
 */
public interface IAiClassService {
    /**
     * 教师创建班级，返回含邀请码的视图。
     */
    AiClassVO createClass(Long teacherUserId, String username, AiClassCreateDTO dto);

    /**
     * 教师我的班级列表（含成员数、作业数）。
     */
    List<AiClassVO> myClasses(Long teacherUserId);

    /**
     * 班级详情。
     */
    AiClassVO classDetail(Long teacherUserId, Long classId);

    /**
     * 班级成员列表。
     */
    List<AiClassMemberVO> classMembers(Long teacherUserId, Long classId);

    /**
     * 学生用邀请码加入班级。
     */
    AiClassVO joinClass(Long studentUserId, String username, AiClassJoinDTO dto);

    /**
     * 学生已加入的班级列表。
     */
    List<AiClassVO> joinedClasses(Long studentUserId);

    /**
     * 通过邀请码预览班级基础信息（不需要登录）。
     * 返回的 VO 不含教师/成员数等敏感字段。
     */
    AiClassVO previewByCode(String inviteCode);

    /**
     * 教师解散班级（软删）。
     */
    int dismissClass(Long teacherUserId, String username, Long classId);

    /**
     * 教师更新班级信息。
     */
    AiClassVO updateClass(Long teacherUserId, String username, Long classId, AiClassUpdateDTO dto);

    /**
     * 教师移除班级成员。
     */
    void removeMember(Long teacherUserId, Long classId, Long studentUserId);

    /**
     * 学生主动退出班级。
     */
    void leaveClass(Long studentUserId, Long classId);
}
