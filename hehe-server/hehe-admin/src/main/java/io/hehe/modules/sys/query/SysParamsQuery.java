package io.hehe.modules.sys.query;

import io.hehe.common.query.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 参数分页查询对象
 *
 * @author xiaoc
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysParamsQuery extends PageQuery {
    /**
     * 参数编码
     */
    private String paramCode;
}
