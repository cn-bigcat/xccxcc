package io.hehe.modules.sec.service;

import cn.hutool.cache.Cache;
import cn.hutool.cache.CacheUtil;
import com.wf.captcha.SpecCaptcha;
import com.wf.captcha.base.Captcha;
import io.hehe.common.redis.RedisKeys;
import io.hehe.common.redis.RedisUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * 验证码服务。
 *
 * @author xiaoc
 */
@Service
public class CaptchaService {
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
     * 本地缓存，5 分钟过期。
     */
    private final Cache<String, String> localCache = CacheUtil.newLRUCache(1000, 1000 * 60 * 5);

    /**
     * 生成图片验证码。
     *
     * @param response 响应对象
     * @param uuid 验证码标识
     * @throws IOException 输出异常
     */
    public void create(HttpServletResponse response, String uuid) throws IOException {
        response.setContentType("image/gif");
        response.setHeader("Pragma", "No-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);

        SpecCaptcha captcha = new SpecCaptcha(150, 40);
        captcha.setLen(5);
        captcha.setCharType(Captcha.TYPE_DEFAULT);
        captcha.out(response.getOutputStream());
        setCache(uuid, captcha.text());
    }

    /**
     * 校验验证码。
     *
     * @param uuid 验证码标识
     * @param code 验证码
     * @return 是否校验成功
     */
    public boolean validate(String uuid, String code) {
        String captcha = getCache(uuid);
        return code.equalsIgnoreCase(captcha);
    }

    /**
     * 写入验证码缓存。
     *
     * @param key 缓存键
     * @param value 缓存值
     */
    private void setCache(String key, String value) {
        if (open) {
            redisUtils.set(RedisKeys.getCaptchaKey(key), value, 300);
            return;
        }
        localCache.put(key, value);
    }

    /**
     * 读取并删除验证码缓存。
     *
     * @param key 缓存键
     * @return 验证码
     */
    private String getCache(String key) {
        if (open) {
            String captcha = (String) redisUtils.get(RedisKeys.getCaptchaKey(key));
            if (captcha != null) {
                redisUtils.delete(RedisKeys.getCaptchaKey(key));
            }
            return captcha;
        }

        String captcha = localCache.get(key);
        if (captcha != null) {
            localCache.remove(key);
        }
        return captcha;
    }
}
