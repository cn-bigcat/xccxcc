package io.hehe.modules.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.hehe.modules.sys.entity.SysDeptEntity;
import io.hehe.modules.sys.query.SysDeptQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 部门管理
 * 
 * @author xiaoc
 */
@Mapper
public interface SysDeptMapper extends BaseMapper<SysDeptEntity> {

    List<SysDeptEntity> getList(@Param("query") SysDeptQuery query);

    SysDeptEntity getById(@Param("id") Long id);

    /**
     * 获取所有部门的id、pid列表
     */
    List<SysDeptEntity> getIdAndPidList();

    /**
     * 根据部门ID，获取所有子部门ID列表
     * @param id   部门ID
     */
    List<Long> getSubDeptIdList(@Param("id") String id);

}
