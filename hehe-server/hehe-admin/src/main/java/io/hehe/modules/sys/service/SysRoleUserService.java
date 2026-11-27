package io.hehe.modules.sys.service;

import cn.hutool.core.collection.CollUtil;
import io.hehe.modules.sys.entity.SysRoleUserEntity;
import io.hehe.modules.sys.mapper.SysRoleUserMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 角色用户关系服务。
 *
 * @author xiaoc
 */
@Service
@AllArgsConstructor
public class SysRoleUserService {
    /**
     * 角色用户关系数据访问对象。
     */
    private final SysRoleUserMapper sysRoleUserMapper;

    /**
     * 保存或修改角色用户关系。
     *
     * @param userId 用户ID
     * @param roleIdList 角色ID列表
     */
    public void saveOrUpdate(Long userId, List<Long> roleIdList) {
        deleteByUserIds(new Long[]{userId});
        if (CollUtil.isEmpty(roleIdList)) {
            return;
        }

        for (Long roleId : roleIdList) {
            SysRoleUserEntity entity = new SysRoleUserEntity();
            entity.setUserId(userId);
            entity.setRoleId(roleId);
            sysRoleUserMapper.insert(entity);
        }
    }

    /**
     * 根据角色ID数组删除关系。
     *
     * @param roleIds 角色ID数组
     */
    public void deleteByRoleIds(Long[] roleIds) {
        sysRoleUserMapper.deleteByRoleIds(roleIds);
    }

    /**
     * 根据用户ID数组删除关系。
     *
     * @param userIds 用户ID数组
     */
    public void deleteByUserIds(Long[] userIds) {
        sysRoleUserMapper.deleteByUserIds(userIds);
    }

    /**
     * 查询用户角色ID列表。
     *
     * @param userId 用户ID
     * @return 角色ID列表
     */
    public List<Long> getRoleIdList(Long userId) {
        return sysRoleUserMapper.getRoleIdList(userId);
    }
}
