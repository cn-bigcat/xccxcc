package io.hehe;

import io.hehe.modules.sys.mapper.SysMenuMapper;
import io.hehe.modules.sys.mapper.SysRoleDataScopeMapper;
import io.hehe.modules.sys.mapper.SysRoleUserMapper;
import io.hehe.modules.sys.service.SysAuthorizationService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class SysAuthorizationServiceTest {
    private final SysMenuMapper menus = mock(SysMenuMapper.class);
    private final SysRoleDataScopeMapper scopes = mock(SysRoleDataScopeMapper.class);
    private final SysRoleUserMapper roles = mock(SysRoleUserMapper.class);
    private final SysAuthorizationService service = new SysAuthorizationService(menus, scopes, roles);

    @Test
    void ordinaryUserReadsOnlyAssignedPermissions() {
        when(menus.getUserPermissionsList(17L)).thenReturn(List.of("read,write", "read", " "));
        assertEquals(Set.of("read", "write"), service.getUserPermissions(17L, 0));
        verify(menus, never()).getPermissionsList();
    }

    @Test
    void existingAdministratorPolicyReadsAllPermissions() {
        when(menus.getPermissionsList()).thenReturn(List.of("manage"));
        assertEquals(Set.of("manage"), service.getUserPermissions(17L, 1));
        verify(menus, never()).getUserPermissionsList(anyLong());
    }

    @Test
    void rolesAndDepartmentsAreResolvedForTheRequestedUser() {
        when(roles.getRoleCodeList(17L)).thenReturn(List.of("reader"));
        when(scopes.getDataScopeList(17L)).thenReturn(List.of(42L));
        assertEquals(List.of("reader"), service.getUserRoleCodes(17L));
        assertEquals(List.of(42L), service.getDataScopeList(17L));
    }
}
