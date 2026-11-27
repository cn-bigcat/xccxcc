package io.hehe.modules.job.query;

import io.hehe.common.query.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 定时任务分页查询对象
 *
 * @author xiaoc
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ScheduleJobQuery extends PageQuery {
    /**
     * Bean名称
     */
    private String beanName;
}
