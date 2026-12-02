package io.hehe.modules.sec.service;

import cn.dev33.satoken.stp.StpInterface;
import io.hehe.modules.sec.user.SecurityUser;
import io.hehe.modules.sec.user.UserDetail;
import io.hehe.modules.sys.service.SysAuthorizationService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Sa-Token 权限数据源：按登录用户动态提供权限集合。
 *
 * @author xiaoc
 */
@Component
@AllArgsConstructor
public class StpInterfaceImpl implements StpInterface {
    private final SysAuthorizationService authorizationService;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        UserDetail user = SecurityUser.getUser();
        return new ArrayList<>(authorizationService.getUserPermissions(user.getId(), user.getSuperAdmin()));
    }

    /**
     * 角色集合：基于 sys_role.code 提供，支持 @SaCheckRole / hasRole 按角色标识鉴权。
     * <p>系统的权限鉴权主线仍是 {@link #getPermissionList}（用户 → 角色 → 菜单 → 权限标识，
     * 全部接口使用 @SaCheckPermission）；角色标识仅用于少量语义上不适合绑定权限项的场景
     * （如"仅管理员角色可操作"）。</p>
     * <p>未配置 code 的角色在查询时自动过滤；code 建议唯一，
     * 与权限标识（sys:user:save 风格）注意命名区分。</p>
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        UserDetail user = SecurityUser.getUser();
        return new ArrayList<>(authorizationService.getUserRoleCodes(user.getId()));
    }
}
