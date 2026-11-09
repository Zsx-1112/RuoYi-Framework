package com.ruoyi.aiedu.config;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import com.ruoyi.aiedu.service.impl.AiTeacherNotifyServiceImpl;

/**
 * Redis Pub/Sub 到本地 SSE 连接的桥接监听器。
 *
 * <p>每个实例都订阅 {@code aiedu:notify:teacher:*}，收到通知后只投递给本实例持有的 SSE 连接，
 * 这样分布在不同实例上的同一位教师的连接都能收到同一份通知。</p>
 *
 * @author ruoyi
 */
@Component
public class AiTeacherNotifyRedisListener implements MessageListener {

    @Autowired
    private AiTeacherNotifyServiceImpl notifyService;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String channel = new String(message.getChannel(), StandardCharsets.UTF_8);
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        notifyService.deliverLocal(channel, body);
    }
}
