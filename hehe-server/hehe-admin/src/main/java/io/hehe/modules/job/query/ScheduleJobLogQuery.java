package io.hehe.modules.job.query;

import io.hehe.common.query.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 定时任务日志分页查询对象
 *
 * @author xiaoc
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ScheduleJobLogQuery extends PageQuery {
    /**
     * 任务ID
     */
    private Long jobId;
}
