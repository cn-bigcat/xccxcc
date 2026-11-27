package io.hehe.modules.log.query;

import io.hehe.common.query.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 登录日志分页查询对象
 *
 * @author xiaoc
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysLogLoginQuery extends PageQuery {
    /**
     * 登录状态
     */
    private Integer status;

    /**
     * 用户名
     */
    private String creatorName;
}
