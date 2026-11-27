package io.hehe.modules.sys.service;

import cn.hutool.core.collection.CollUtil;
import io.hehe.modules.sys.entity.SysRoleMenuEntity;
import io.hehe.modules.sys.mapper.SysRoleMenuMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色菜单关系服务。
 *
 * @author xiaoc
 */
@Service
@AllArgsConstructor
public class SysRoleMenuService {
    /**
     * 角色菜单关系数据访问对象。
     */
    private final SysRoleMenuMapper sysRoleMenuMapper;

    /**
     * 根据角色ID查询菜单ID列表。
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    public List<Long> getMenuIdList(Long roleId) {
        return sysRoleMenuMapper.getMenuIdList(roleId);
    }

    /**
     * 保存或修改角色菜单关系。
     *
     * @param roleId 角色ID
     * @param menuIdList 菜单ID列表
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdate(Long roleId, List<Long> menuIdList) {
        deleteByRoleIds(new Long[]{roleId});
        if (CollUtil.isEmpty(menuIdList)) {
            return;
        }

        for (Long menuId : menuIdList) {
            SysRoleMenuEntity entity = new SysRoleMenuEntity();
            entity.setMenuId(menuId);
            entity.setRoleId(roleId);
            sysRoleMenuMapper.insert(entity);
        }
    }

    /**
     * 根据角色ID数组删除关系。
     *
     * @param roleIds 角色ID数组
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteByRoleIds(Long[] roleIds) {
        sysRoleMenuMapper.deleteByRoleIds(roleIds);
    }

    /**
     * 根据菜单ID删除关系。
     *
     * @param menuId 菜单ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteByMenuId(Long menuId) {
        sysRoleMenuMapper.deleteByMenuId(menuId);
    }
}
