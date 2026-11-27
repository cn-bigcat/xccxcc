package io.hehe.modules.sys.query;

import lombok.Data;

import java.util.List;

/**
 * 部门查询对象
 *
 * @author xiaoc
 */
@Data
public class SysDeptQuery {
    /**
     * 当前用户可访问的部门ID列表
     */
    private List<Long> deptIdList;
}
