package com.ruoyi.aiedu.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

import com.ruoyi.aiedu.service.impl.AiTeacherNotifyServiceImpl;

/**
 * 教师实时通知的 Redis Pub/Sub 订阅容器。
 *
 * <p>订阅 {@code aiedu:notify:teacher:*}，把业务侧发出的通知广播给所有实例上的 SSE 连接，
 * 使 SSE 连接与触发通知的业务代码可以分布在不同实例。</p>
 *
 * @author ruoyi
 */
@Configuration
public class AiTeacherNotifyRedisConfig {

    static final String CHANNEL_PATTERN = AiTeacherNotifyServiceImpl.CHANNEL_PREFIX + "*";

    @Bean
    public RedisMessageListenerContainer teacherNotifyListenerContainer(RedisConnectionFactory connectionFactory,
                                                                        AiTeacherNotifyRedisListener listener) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(listener, new PatternTopic(CHANNEL_PATTERN));
        return container;
    }
}
