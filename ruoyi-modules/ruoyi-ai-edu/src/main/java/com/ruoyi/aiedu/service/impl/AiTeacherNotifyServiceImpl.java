package com.ruoyi.aiedu.service.impl;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.aiedu.service.IAiTeacherNotifyService;

/**
 * SSE 实时消息中心。
 *
 * <p>本实例用 {@link CopyOnWriteArrayList} 维护每个教师的连接；跨实例投递走 Redis Pub/Sub
 * （频道 {@code aiedu:notify:teacher:{teacherUserId}}），因此 SSE 连接与触发通知的业务代码
 * 可以分布在不同实例。Redis 不可用时降级为仅投递本实例连接，单机环境照常工作。
 *
 * @author ruoyi
 */
@Service
public class AiTeacherNotifyServiceImpl implements IAiTeacherNotifyService {

    private static final Logger log = LoggerFactory.getLogger(AiTeacherNotifyServiceImpl.class);

    /**
     * Redis 广播频道前缀，完整频道形如 aiedu:notify:teacher:1001
     */
    public static final String CHANNEL_PREFIX = "aiedu:notify:teacher:";

    @Autowired
    private StringRedisTemplate redis;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 教师 ID → 全部订阅连接
     */
    private final Map<Long, List<SseEmitter>> emitters = new ConcurrentHashMap<>();

    /**
     * 客户端心跳超时 30 分钟
     */
    private static final long EMITTER_TIMEOUT = 30L * 60 * 1000;

    /**
     * 教师订阅（建立 SSE 连接时由 Controller 调用）。
     */
    public SseEmitter subscribe(Long teacherUserId) {
        SseEmitter emitter = new SseEmitter(EMITTER_TIMEOUT);
        emitters.computeIfAbsent(teacherUserId, k -> new CopyOnWriteArrayList<>()).add(emitter);
        emitter.onCompletion(() -> removeEmitter(teacherUserId, emitter));
        emitter.onTimeout(() -> removeEmitter(teacherUserId, emitter));
        emitter.onError(e -> removeEmitter(teacherUserId, emitter));
        try {
            // 先发一条 connected 帧，便于客户端确认连接
            emitter.send(SseEmitter.event().name("connected").data("ok"));
        } catch (IOException e) {
            removeEmitter(teacherUserId, emitter);
        }
        log.info("SSE subscribe: teacherId={}, active={}", teacherUserId, countActive(teacherUserId));
        return emitter;
    }

    private void removeEmitter(Long teacherUserId, SseEmitter emitter) {
        List<SseEmitter> list = emitters.get(teacherUserId);
        if (list != null) {
            list.remove(emitter);
            if (list.isEmpty()) {
                emitters.remove(teacherUserId);
            }
        }
    }

    private long countActive(Long teacherUserId) {
        List<SseEmitter> list = emitters.get(teacherUserId);
        return list == null ? 0 : list.size();
    }

    @Override
    public void publish(Long teacherUserId, String event, Map<String, Object> payload) {
        String channel = CHANNEL_PREFIX + teacherUserId;
        TeacherNotifyMessage message = new TeacherNotifyMessage(event, payload);
        String body;
        try {
            body = objectMapper.writeValueAsString(message);
        } catch (Exception ex) {
            log.warn("通知序列化失败，已丢弃: teacherId={}, err={}", teacherUserId, ex.getMessage());
            return;
        }
        try {
            redis.convertAndSend(channel, body);
        } catch (Exception ex) {
            log.warn("通知发布到Redis失败，降级为仅投递本实例连接: teacherId={}, err={}",
                    teacherUserId, ex.getMessage());
            deliver(channel, message);
        }
    }

    /**
     * 处理 Redis Pub/Sub 收到的通知，只投递给本实例持有的 SSE 连接。
     */
    public void deliverLocal(String channel, String body) {
        try {
            deliver(channel, objectMapper.readValue(body, TeacherNotifyMessage.class));
        } catch (Exception ex) {
            log.warn("Redis通知解析失败: channel={}, err={}", channel, ex.getMessage());
        }
    }

    private void deliver(String channel, TeacherNotifyMessage message) {
        Long teacherUserId = parseTeacherId(channel);
        if (teacherUserId == null) {
            return;
        }
        List<SseEmitter> list = emitters.get(teacherUserId);
        if (list == null || list.isEmpty()) {
            return;
        }
        for (SseEmitter emitter : list) {
            try {
                emitter.send(SseEmitter.event().name(message.getEvent())
                        .data(message.getPayload(), MediaType.APPLICATION_JSON));
            } catch (Exception e) {
                log.warn("SSE send failed, remove emitter: {}", e.getMessage());
                removeEmitter(teacherUserId, emitter);
            }
        }
    }

    private static Long parseTeacherId(String channel) {
        if (channel == null || !channel.startsWith(CHANNEL_PREFIX)) {
            return null;
        }
        try {
            return Long.valueOf(channel.substring(CHANNEL_PREFIX.length()));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    @Override
    public void publishToClassTeachers(List<Long> teacherUserIds, String event, Map<String, Object> payload) {
        if (teacherUserIds == null) {
            return;
        }
        for (Long tid : teacherUserIds) {
            publish(tid, event, payload);
        }
    }
}
