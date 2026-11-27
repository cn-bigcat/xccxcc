package io.hehe.modules.sys.service;

import cn.hutool.core.collection.CollUtil;
import io.hehe.modules.sys.entity.SysRoleDataScopeEntity;
import io.hehe.modules.sys.mapper.SysRoleDataScopeMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色数据权限服务。
 *
 * @author xiaoc
 */
@Service
@AllArgsConstructor
public class SysRoleDataScopeService {
    /**
     * 角色数据权限数据访问对象。
     */
    private final SysRoleDataScopeMapper sysRoleDataScopeMapper;

    /**
     * 根据角色ID查询部门ID列表。
     *
     * @param roleId 角色ID
     * @return 部门ID列表
     */
    public List<Long> getDeptIdList(Long roleId) {
        return sysRoleDataScopeMapper.getDeptIdList(roleId);
    }

    /**
     * 保存或修改角色数据权限。
     *
     * @param roleId 角色ID
     * @param deptIdList 部门ID列表
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdate(Long roleId, List<Long> deptIdList) {
        deleteByRoleIds(new Long[]{roleId});
        if (CollUtil.isEmpty(deptIdList)) {
            return;
        }

        for (Long deptId : deptIdList) {
            SysRoleDataScopeEntity entity = new SysRoleDataScopeEntity();
            entity.setDeptId(deptId);
            entity.setRoleId(roleId);
            sysRoleDataScopeMapper.insert(entity);
        }
    }

    /**
     * 根据角色ID数组删除关系。
     *
     * @param roleIds 角色ID数组
     */
    public void deleteByRoleIds(Long[] roleIds) {
        sysRoleDataScopeMapper.deleteByRoleIds(roleIds);
    }
}
