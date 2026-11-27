package io.hehe.modules.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.hehe.modules.sys.entity.SysRoleUserEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色用户关系
 *
 * @author xiaoc
 * @since 1.0.0
 */
@Mapper
public interface SysRoleUserMapper extends BaseMapper<SysRoleUserEntity> {

    /**
     * 根据角色ids，删除角色用户关系
     * @param roleIds 角色ids
     */
    void deleteByRoleIds(@Param("roleIds") Long[] roleIds);

    /**
     * 根据用户id，删除角色用户关系
     * @param userIds 用户ids
     */
    void deleteByUserIds(@Param("userIds") Long[] userIds);

    /**
     * 角色ID列表
     * @param userId  用户ID
     *
     * @return
     */
    List<Long> getRoleIdList(@Param("userId") Long userId);

    /**
     * 查询用户角色标识列表
     *
     * @param userId 用户ID
     * @return 角色标识列表
     */
    List<String> getRoleCodeList(@Param("userId") Long userId);
}
