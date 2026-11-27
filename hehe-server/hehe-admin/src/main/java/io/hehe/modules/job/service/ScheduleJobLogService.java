package io.hehe.modules.job.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.hehe.common.constant.Constant;
import io.hehe.common.query.PageQueryUtils;
import io.hehe.common.utils.ConvertUtils;
import io.hehe.modules.job.dto.ScheduleJobLogDTO;
import io.hehe.modules.job.entity.ScheduleJobLogEntity;
import io.hehe.modules.job.mapper.ScheduleJobLogMapper;
import io.hehe.modules.job.query.ScheduleJobLogQuery;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * 定时任务日志服务。
 *
 * @author xiaoc
 */
@Service
@AllArgsConstructor
public class ScheduleJobLogService {
    /**
     * 允许排序的字段。
     */
    private static final Set<String> ALLOWED_ORDER_FIELDS = Set.of("create_date", "job_id");

    /**
     * 定时任务日志数据访问对象。
     */
    private final ScheduleJobLogMapper scheduleJobLogMapper;

    /**
     * 分页查询定时任务日志。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    public Page<ScheduleJobLogDTO> page(ScheduleJobLogQuery query) {
        Page<ScheduleJobLogEntity> page = PageQueryUtils.build(query, Constant.CREATE_DATE, false, ALLOWED_ORDER_FIELDS);
        Page<ScheduleJobLogEntity> entityPage = scheduleJobLogMapper.selectPage(page, getWrapper(query));
        return ConvertUtils.sourceToTarget(entityPage, ScheduleJobLogDTO.class);
    }

    /**
     * 根据ID查询定时任务日志。
     *
     * @param id 日志ID
     * @return 日志信息
     */
    public ScheduleJobLogDTO get(Long id) {
        ScheduleJobLogEntity entity = scheduleJobLogMapper.selectById(id);
        return ConvertUtils.sourceToTarget(entity, ScheduleJobLogDTO.class);
    }

    /**
     * 保存定时任务日志。
     *
     * @param entity 日志实体
     */
    public void save(ScheduleJobLogEntity entity) {
        scheduleJobLogMapper.insert(entity);
    }

    /**
     * 构造查询条件。
     *
     * @param query 查询对象
     * @return 查询条件
     */
    private LambdaQueryWrapper<ScheduleJobLogEntity> getWrapper(ScheduleJobLogQuery query) {
        LambdaQueryWrapper<ScheduleJobLogEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getJobId() != null, ScheduleJobLogEntity::getJobId, query.getJobId());
        return wrapper;
    }
}
