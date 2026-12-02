package io.hehe.modules.sys.service;

import cn.hutool.core.util.StrUtil;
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

@Service
@AllArgsConstructor
public class SysAuthorizationService {
    private final SysMenuMapper sysMenuMapper;
    private final SysRoleDataScopeMapper sysRoleDataScopeMapper;
    private final SysRoleUserMapper sysRoleUserMapper;

    public Set<String> getUserPermissions(Long userId, int superAdmin) {
        List<String> entries = superAdmin == SuperAdminEnum.YES.value()
                ? sysMenuMapper.getPermissionsList()
                : sysMenuMapper.getUserPermissionsList(userId);
        Set<String> permissions = new HashSet<>();
        for (String entry : entries) {
            if (StrUtil.isNotBlank(entry)) {
                permissions.addAll(Arrays.asList(entry.trim().split(",")));
            }
        }
        return permissions;
    }

    public List<Long> getDataScopeList(Long userId) {
        return sysRoleDataScopeMapper.getDataScopeList(userId);
    }

    public List<String> getUserRoleCodes(Long userId) {
        return sysRoleUserMapper.getRoleCodeList(userId);
    }
}
