package io.hehe.modules.sys.redis;

import io.hehe.common.redis.RedisKeys;
import io.hehe.common.redis.RedisUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 系统参数缓存（Redis Hash）。
 * <p>当 {@code hehe.redis.open=false} 时所有操作降级为空操作，读取返回 null（回源数据库）。</p>
 *
 * @author xiaoc
 */
@Component
public class SysParamsRedis {
    private final RedisUtils redisUtils;
    private final boolean open;

    public SysParamsRedis(RedisUtils redisUtils,
                          @Value("${hehe.redis.open:false}") boolean open) {
        this.redisUtils = redisUtils;
        this.open = open;
    }

    /**
     * 批量移除参数缓存。
     *
     * @param paramCodes 参数编码
     */
    public void delete(Object[] paramCodes) {
        if (!open) {
            return;
        }
        redisUtils.hDel(RedisKeys.getSysParamsKey(), paramCodes);
    }

    /**
     * 写入参数缓存。
     *
     * @param paramCode  参数编码
     * @param paramValue 参数值
     */
    public void set(String paramCode, String paramValue) {
        if (!open || paramValue == null) {
            return;
        }
        redisUtils.hSet(RedisKeys.getSysParamsKey(), paramCode, paramValue);
    }

    /**
     * 读取参数缓存。
     *
     * @param paramCode 参数编码
     * @return 缓存的参数值，未启用缓存或未命中时返回 null
     */
    public String get(String paramCode) {
        if (!open) {
            return null;
        }
        return (String) redisUtils.hGet(RedisKeys.getSysParamsKey(), paramCode);
    }
}
