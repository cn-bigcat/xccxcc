package io.hehe.common.query;

import io.hehe.common.constant.Constant;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 分页查询基类，统一承载分页与排序参数
 *
 * @author xiaoc
 */
@Data
public class PageQuery {
    /**
     * 当前页码，从1开始
     */
    @Min(value = 1, message = "page must be greater than or equal to 1")
    private long page = 1L;

    /**
     * 每页记录数
     */
    @Min(value = 1, message = "limit must be greater than or equal to 1")
    @Max(value = 100, message = "limit must be less than or equal to 100")
    private long limit = 10L;

    /**
     * 排序字段
     */
    private String orderField;

    /**
     * 排序方向
     */
    private String order = Constant.DESC;
}
