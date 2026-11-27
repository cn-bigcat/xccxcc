package io.hehe.modules.log.query;

import io.hehe.common.query.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 操作日志分页查询对象
 *
 * @author xiaoc
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysLogOperationQuery extends PageQuery {
    /**
     * 操作状态
     */
    private Integer status;
}
