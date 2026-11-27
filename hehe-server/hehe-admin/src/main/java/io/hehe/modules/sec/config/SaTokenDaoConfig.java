package io.hehe.modules.sec.config;

import cn.dev33.satoken.dao.SaTokenDaoForRedisTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;

/**
 * Sa-Token 会话存储装配：
 * <ul>
 *     <li>{@code hehe.redis.open=true}：会话持久化到 Redis（重启不丢、支持多实例共享）</li>
 *     <li>{@code hehe.redis.open=false}（默认）：使用 Sa-Token 内置内存会话</li>
 * </ul>
 * <p>自动配置已在 application.yml 中排除，避免 Redis 关闭时仍强制走 Redis。</p>
 *
 * @author xiaoc
 */
@Configuration
public class SaTokenDaoConfig {

    @Bean
    @ConditionalOnProperty(name = "hehe.redis.open", havingValue = "true")
    public SaTokenDaoForRedisTemplate saTokenDaoForRedisTemplate(RedisConnectionFactory connectionFactory) {
        SaTokenDaoForRedisTemplate dao = new SaTokenDaoForRedisTemplate();
        dao.init(connectionFactory);
        return dao;
    }
}
