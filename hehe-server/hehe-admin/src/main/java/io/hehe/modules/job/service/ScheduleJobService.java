package io.hehe.modules.job.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.hehe.common.constant.Constant;
import io.hehe.common.query.PageQueryUtils;
import io.hehe.common.utils.ConvertUtils;
import io.hehe.modules.job.dto.ScheduleJobDTO;
import io.hehe.modules.job.entity.ScheduleJobEntity;
import io.hehe.modules.job.mapper.ScheduleJobMapper;
import io.hehe.modules.job.query.ScheduleJobQuery;
import io.hehe.modules.job.utils.ScheduleUtils;
import lombok.AllArgsConstructor;
import org.quartz.Scheduler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 定时任务服务。
 *
 * @author xiaoc
 */
@Service
@AllArgsConstructor
public class ScheduleJobService {
    /**
     * 允许排序的字段。
     */
    private static final Set<String> ALLOWED_ORDER_FIELDS = Set.of("create_date", "bean_name", "status");

    /**
     * 定时任务数据访问对象。
     */
    private final ScheduleJobMapper scheduleJobMapper;
    /**
     * Quartz 调度器。
     */
    private final Scheduler scheduler;

    /**
     * 分页查询定时任务。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    public Page<ScheduleJobDTO> page(ScheduleJobQuery query) {
        Page<ScheduleJobEntity> page = PageQueryUtils.build(query, Constant.CREATE_DATE, false, ALLOWED_ORDER_FIELDS);
        Page<ScheduleJobEntity> entityPage = scheduleJobMapper.selectPage(page, getWrapper(query));
        return ConvertUtils.sourceToTarget(entityPage, ScheduleJobDTO.class);
    }

    /**
     * 根据ID查询定时任务。
     *
     * @param id 任务ID
     * @return 定时任务信息
     */
    public ScheduleJobDTO get(Long id) {
        ScheduleJobEntity entity = scheduleJobMapper.selectById(id);
        return ConvertUtils.sourceToTarget(entity, ScheduleJobDTO.class);
    }

    /**
     * 保存定时任务。
     *
     * @param dto 定时任务传输对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void save(ScheduleJobDTO dto) {
        ScheduleJobEntity entity = ConvertUtils.sourceToTarget(dto, ScheduleJobEntity.class);
        entity.setStatus(Constant.ScheduleStatus.NORMAL.getValue());
        scheduleJobMapper.insert(entity);
        ScheduleUtils.createScheduleJob(scheduler, entity);
    }

    /**
     * 更新定时任务。
     *
     * @param dto 定时任务传输对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(ScheduleJobDTO dto) {
        ScheduleJobEntity entity = ConvertUtils.sourceToTarget(dto, ScheduleJobEntity.class);
        ScheduleUtils.updateScheduleJob(scheduler, entity);
        scheduleJobMapper.updateById(entity);
    }

    /**
     * 批量删除定时任务。
     *
     * @param ids 任务ID数组
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(Long[] ids) {
        for (Long id : ids) {
            ScheduleUtils.deleteScheduleJob(scheduler, id);
        }
        scheduleJobMapper.deleteByIds(Arrays.asList(ids));
    }

    /**
     * 批量更新任务状态。
     *
     * @param ids 任务ID数组
     * @param status 状态值
     * @return 更新条数
     */
    public int updateBatch(Long[] ids, int status) {
        Map<String, Object> map = new HashMap<>(2);
        map.put("ids", ids);
        map.put("status", status);
        return scheduleJobMapper.updateBatch(map);
    }

    /**
     * 立即执行任务。
     *
     * @param ids 任务ID数组
     */
    @Transactional(rollbackFor = Exception.class)
    public void run(Long[] ids) {
        for (Long id : ids) {
            ScheduleUtils.run(scheduler, scheduleJobMapper.selectById(id));
        }
    }

    /**
     * 暂停任务。
     *
     * @param ids 任务ID数组
     */
    @Transactional(rollbackFor = Exception.class)
    public void pause(Long[] ids) {
        for (Long id : ids) {
            ScheduleUtils.pauseJob(scheduler, id);
        }
        updateBatch(ids, Constant.ScheduleStatus.PAUSE.getValue());
    }

    /**
     * 恢复任务。
     *
     * @param ids 任务ID数组
     */
    @Transactional(rollbackFor = Exception.class)
    public void resume(Long[] ids) {
        for (Long id : ids) {
            ScheduleUtils.resumeJob(scheduler, id);
        }
        updateBatch(ids, Constant.ScheduleStatus.NORMAL.getValue());
    }

    /**
     * 构造查询条件。
     *
     * @param query 查询对象
     * @return 查询条件
     */
    private LambdaQueryWrapper<ScheduleJobEntity> getWrapper(ScheduleJobQuery query) {
        LambdaQueryWrapper<ScheduleJobEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(query.getBeanName()), ScheduleJobEntity::getBeanName, query.getBeanName());
        return wrapper;
    }
}
