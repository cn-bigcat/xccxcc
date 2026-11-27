package io.hehe.common.redis;

import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Collection;
import java.util.Map;

/**
 * Redis 访问组件：封装常用 String / Hash / List 操作。
 *
 * @author xiaoc
 */
@Component
public class RedisUtils {
    /** 默认过期时长：24 小时（秒） */
    public static final long DEFAULT_EXPIRE = 60 * 60 * 24L;
    /** 过期时长：1 小时（秒） */
    public static final long HOUR_ONE_EXPIRE = 60 * 60L;
    /** 过期时长：6 小时（秒） */
    public static final long HOUR_SIX_EXPIRE = 60 * 60 * 6L;
    /** 不过期 */
    public static final long NOT_EXPIRE = -1L;

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisUtils(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // ---------- String ----------

    public void set(String key, Object value, long expire) {
        redisTemplate.opsForValue().set(key, value);
        if (expire != NOT_EXPIRE) {
            expire(key, expire);
        }
    }

    public void set(String key, Object value) {
        set(key, value, DEFAULT_EXPIRE);
    }

    public Object get(String key, long expire) {
        Object value = redisTemplate.opsForValue().get(key);
        if (expire != NOT_EXPIRE) {
            expire(key, expire);
        }
        return value;
    }

    public Object get(String key) {
        return get(key, NOT_EXPIRE);
    }

    public void delete(String key) {
        redisTemplate.delete(key);
    }

    public void delete(Collection<String> keys) {
        redisTemplate.delete(keys);
    }

    public void expire(String key, long expire) {
        redisTemplate.expire(key, Duration.ofSeconds(expire));
    }

    /**
     * 原子自增并刷新过期时间。
     *
     * @param key 键
     * @param expire 过期时长（秒），NOT_EXPIRE 表示不过期
     * @return 自增后的值
     */
    public long increment(String key, long expire) {
        Long value = redisTemplate.opsForValue().increment(key);
        if (expire != NOT_EXPIRE) {
            expire(key, expire);
        }
        return value == null ? 0L : value;
    }

    // ---------- Hash ----------

    public Object hGet(String key, String field) {
        return redisTemplate.opsForHash().get(key, field);
    }

    public Map<String, Object> hGetAll(String key) {
        HashOperations<String, String, Object> hashOperations = redisTemplate.opsForHash();
        return hashOperations.entries(key);
    }

    public void hMSet(String key, Map<String, Object> map) {
        hMSet(key, map, DEFAULT_EXPIRE);
    }

    public void hMSet(String key, Map<String, Object> map, long expire) {
        redisTemplate.opsForHash().putAll(key, map);
        if (expire != NOT_EXPIRE) {
            expire(key, expire);
        }
    }

    public void hSet(String key, String field, Object value) {
        hSet(key, field, value, DEFAULT_EXPIRE);
    }

    public void hSet(String key, String field, Object value, long expire) {
        redisTemplate.opsForHash().put(key, field, value);
        if (expire != NOT_EXPIRE) {
            expire(key, expire);
        }
    }

    public void hDel(String key, Object... fields) {
        redisTemplate.opsForHash().delete(key, fields);
    }

    // ---------- List ----------

    public void leftPush(String key, Object value) {
        leftPush(key, value, DEFAULT_EXPIRE);
    }

    public void leftPush(String key, Object value, long expire) {
        redisTemplate.opsForList().leftPush(key, value);
        if (expire != NOT_EXPIRE) {
            expire(key, expire);
        }
    }

    public Object rightPop(String key) {
        return redisTemplate.opsForList().rightPop(key);
    }
}
