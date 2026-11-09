package com.ruoyi.aiedu.service.impl;

import java.util.Map;

/**
 * 教师通知在 Redis Pub/Sub 频道上流转的消息体。
 *
 * @author ruoyi
 */
final class TeacherNotifyMessage {

    private String event;
    private Map<String, Object> payload;

    TeacherNotifyMessage() {
    }

    TeacherNotifyMessage(String event, Map<String, Object> payload) {
        this.event = event;
        this.payload = payload;
    }

    public String getEvent() {
        return event;
    }

    public void setEvent(String event) {
        this.event = event;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }

    public void setPayload(Map<String, Object> payload) {
        this.payload = payload;
    }
}
