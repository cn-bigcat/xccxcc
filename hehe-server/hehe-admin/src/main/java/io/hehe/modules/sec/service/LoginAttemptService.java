package io.hehe.modules.sec.service;

import cn.hutool.cache.CacheUtil;
import cn.hutool.cache.impl.TimedCache;
import io.hehe.common.redis.RedisKeys;
import io.hehe.common.redis.RedisUtils;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 登录失败防护：同一账号连续失败达到阈值后临时锁定。
 * <p>开启 Redis 时计数与锁定状态存入 Redis（多实例共享、重启不失效）；
 * 未开启时降级为本地内存（单实例场景）。记录在无失败发生一段时间后自动过期。</p>
 *
 * @author xiaoc
 */
@Service
public class LoginAttemptService {
    /**
     * 连续失败锁定阈值
     */
    static final int MAX_ATTEMPTS = 5;
    /**
     * 锁定时长（秒）：15 分钟
     */
    static final long LOCK_DURATION_SECONDS = 15 * 60L;
    /**
     * 失败计数保留时长（毫秒）：24 小时
     */
    private static final long RECORD_TTL_MILLIS = 24 * 60 * 60 * 1000L;
    /**
     * 失败计数保留时长（秒）：24 小时
     */
    private static final long RECORD_TTL_SECONDS = 24 * 60 * 60L;

    /**
     * Redis 工具。
     */
    @Resource
    private RedisUtils redisUtils;
    /**
     * 是否开启 Redis 缓存。
     */
    @Value("${hehe.redis.open: false}")
    private boolean open;
    /**
     * 内存模式的失败记录。
     */
    private final TimedCache<String, AttemptRecord> attempts = CacheUtil.newTimedCache(RECORD_TTL_MILLIS);

    /**
     * 是否处于锁定窗口内。
     *
     * @param username 登录账号
     * @return true：锁定中，应直接拒绝登录
     */
    public boolean isLocked(String username) {
        if (open) {
            return redisUtils.get(RedisKeys.getLoginLockKey(username)) != null;
        }
        AttemptRecord record = attempts.get(username, false);
        return record != null && System.currentTimeMillis() < record.lockedUntil;
    }

    /**
     * 登录成功：清除失败计数与锁定状态。
     *
     * @param username 登录账号
     */
    public void onSuccess(String username) {
        if (open) {
            redisUtils.delete(RedisKeys.getLoginFailKey(username));
            redisUtils.delete(RedisKeys.getLoginLockKey(username));
            return;
        }
        attempts.remove(username);
    }

    /**
     * 登录失败：累计计数，达到阈值进入锁定。
     *
     * @param username 登录账号
     */
    public void onFailure(String username) {
        if (open) {
            long count = redisUtils.increment(RedisKeys.getLoginFailKey(username), RECORD_TTL_SECONDS);
            if (count >= MAX_ATTEMPTS) {
                redisUtils.set(RedisKeys.getLoginLockKey(username), 1, LOCK_DURATION_SECONDS);
            }
            return;
        }

        AttemptRecord record = attempts.get(username, false);
        if (record == null) {
            attempts.put(username, new AttemptRecord());
        } else {
            record.fail();
        }
    }

    /**
     * 失败计数记录（内存模式）。
     */
    private static final class AttemptRecord {
        final AtomicInteger failCount = new AtomicInteger(0);
        volatile long lockedUntil = 0;

        AttemptRecord() {
            fail();
        }

        void fail() {
            if (failCount.incrementAndGet() >= MAX_ATTEMPTS) {
                lockedUntil = System.currentTimeMillis() + LOCK_DURATION_SECONDS * 1000L;
            }
        }
    }
}
