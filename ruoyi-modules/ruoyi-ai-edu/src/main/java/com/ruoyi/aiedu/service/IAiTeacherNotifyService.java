package com.ruoyi.aiedu.service;

import java.util.List;
import java.util.Map;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * 教师端实时消息中心。
 *
 * <p>实现：SSE（Server-Sent Events）。每个教师可订阅一个事件流，
 * 班级有新成员加入或有新预警时主动推送通知。
 * 通知经 Redis Pub/Sub 广播，SSE 连接与触发方分布在不同实例也能送达。
 *
 * @author ruoyi
 */
public interface IAiTeacherNotifyService {

    /**
     * 学生加入班级事件
     */
    String EVENT_MEMBER_JOINED = "member:joined";
    /**
     * 预警触发事件
     */
    String EVENT_WARNING = "warning:triggered";
    /**
     * 新作业提交事件
     */
    String EVENT_SUBMISSION_NEW = "submission:new";
    /**
     * 成绩更新事件
     */
    String EVENT_GRADE_UPDATE = "grade:update";

    /**
     * 订阅 SSE（教师在前端打开班级管理页时建立连接）。
     */
    SseEmitter subscribe(Long teacherUserId);

    /**
     * 推一条事件给指定教师。
     *
     * @param teacherUserId 接收方教师 ID
     * @param event         事件名（前端 EventSource addEventListener 用）
     * @param payload       JSON 数据
     */
    void publish(Long teacherUserId, String event, Map<String, Object> payload);

    /**
     * 推一条事件给指定教师，关注其全部订阅的班级
     */
    void publishToClassTeachers(List<Long> teacherUserIds, String event, Map<String, Object> payload);
}
