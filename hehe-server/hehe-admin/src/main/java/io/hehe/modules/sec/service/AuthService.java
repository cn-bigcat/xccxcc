package io.hehe.modules.sec.service;

import cn.hutool.core.util.StrUtil;
import io.hehe.modules.sec.user.UserDetail;
import io.hehe.modules.sys.enums.SuperAdminEnum;
import io.hehe.modules.sys.mapper.SysMenuMapper;
import io.hehe.modules.sys.mapper.SysRoleDataScopeMapper;
import io.hehe.modules.sys.mapper.SysRoleUserMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 认证支撑服务：权限集合与数据权限部门列表的查询。
 *
 * @author xiaoc
 */
@Service
@AllArgsConstructor
public class AuthService {
    /**
     * 菜单数据访问对象。
     */
    private final SysMenuMapper sysMenuMapper;
    /**
     * 角色数据权限数据访问对象。
     */
    private final SysRoleDataScopeMapper sysRoleDataScopeMapper;
    /**
     * 角色用户关系数据访问对象。
     */
    private final SysRoleUserMapper sysRoleUserMapper;

    /**
     * 获取用户权限列表。
     *
     * @param user 用户信息
     * @return 权限集合
     */
    public Set<String> getUserPermissions(UserDetail user) {
        List<String> permissionsList;
        if (user.getSuperAdmin() == SuperAdminEnum.YES.value()) {
            permissionsList = sysMenuMapper.getPermissionsList();
        } else {
            permissionsList = sysMenuMapper.getUserPermissionsList(user.getId());
        }

        Set<String> permsSet = new HashSet<>();
        for (String permissions : permissionsList) {
            if (StrUtil.isBlank(permissions)) {
                continue;
            }
            permsSet.addAll(Arrays.asList(permissions.trim().split(",")));
        }
        return permsSet;
    }

    /**
     * 获取用户数据权限部门列表。
     *
     * @param userId 用户ID
     * @return 部门ID列表
     */
    public List<Long> getDataScopeList(Long userId) {
        return sysRoleDataScopeMapper.getDataScopeList(userId);
    }

    /**
     * 获取用户角色标识列表（未配置 code 的角色自动过滤）。
     *
     * @param userId 用户ID
     * @return 角色标识集合
     */
    public List<String> getUserRoleCodes(Long userId) {
        return sysRoleUserMapper.getRoleCodeList(userId);
    }
}
