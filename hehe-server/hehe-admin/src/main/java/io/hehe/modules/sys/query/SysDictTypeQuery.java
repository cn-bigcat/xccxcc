package io.hehe.modules.sys.query;

import io.hehe.common.query.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典类型分页查询对象
 *
 * @author xiaoc
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysDictTypeQuery extends PageQuery {
    /**
     * 字典类型编码
     */
    private String dictType;

    /**
     * 字典类型名称
     */
    private String dictName;
}
