package io.hehe.modules.sys.query;

import io.hehe.common.query.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 角色分页查询对象
 *
 * @author xiaoc
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysRoleQuery extends PageQuery {
    /**
     * 角色名称
     */
    private String name;

    /**
     * 当前用户可访问的部门ID列表
     */
    private List<Long> deptIdList;
}
