package io.hehe.modules.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.hehe.modules.sys.entity.SysUserEntity;
import io.hehe.modules.sys.query.SysUserQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统用户
 * 
 * @author xiaoc
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUserEntity> {

	List<SysUserEntity> selectPageList(@Param("page") Page<SysUserEntity> page, @Param("query") SysUserQuery query);

	List<SysUserEntity> selectQueryList(@Param("query") SysUserQuery query);

	SysUserEntity getById(@Param("id") Long id);

	SysUserEntity getByUsername(@Param("username") String username);

	int updatePassword(@Param("id") Long id, @Param("newPassword") String newPassword);

	/**
	 * 根据部门ID，查询用户数
	 */
	int getCountByDeptId(@Param("deptId") Long deptId);

	/**
	 * 根据部门ID,查询用户ID列表
	 */
	List<Long> getUserIdListByDeptId(@Param("deptIdList") List<Long> deptIdList);
}
