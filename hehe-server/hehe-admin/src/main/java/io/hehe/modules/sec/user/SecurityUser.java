package io.hehe.modules.sec.user;

import cn.dev33.satoken.stp.StpUtil;
import io.hehe.common.constant.Constant;

/**
 * 当前登录用户访问工具（基于 Sa-Token 会话）
 *
 * @author xiaoc
 */
public class SecurityUser {

    /**
     * 获取用户信息（未登录时返回空模型）
     */
    public static UserDetail getUser() {
        if (!StpUtil.isLogin()) {
            return new UserDetail();
        }

        Object user = StpUtil.getSession().get(Constant.SESSION_USER_KEY);
        if (user instanceof UserDetail userDetail) {
            return userDetail;
        }

        return new UserDetail();
    }

    /**
     * 获取用户ID
     */
    public static Long getUserId() {
        return getUser().getId();
    }

    /**
     * 获取部门ID
     */
    public static Long getDeptId() {
        return getUser().getDeptId();
    }
}
