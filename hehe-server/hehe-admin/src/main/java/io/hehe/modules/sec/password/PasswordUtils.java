package io.hehe.modules.sec.password;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码工具：BCrypt 加密与校验
 *
 * @author xiaoc
 * @since 1.0.0
 */
public final class PasswordUtils {
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    private PasswordUtils() {
    }

    /**
     * 加密
     *
     * @param rawPassword 明文密码
     * @return BCrypt 摘要
     */
    public static String encode(String rawPassword) {
        return ENCODER.encode(rawPassword);
    }

    /**
     * 比较密码是否相等
     *
     * @param rawPassword 明文密码
     * @param password    加密后密码
     * @return true：相等
     */
    public static boolean matches(String rawPassword, String password) {
        return ENCODER.matches(rawPassword, password);
    }
}
