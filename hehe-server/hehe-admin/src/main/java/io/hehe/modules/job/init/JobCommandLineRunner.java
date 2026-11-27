package io.hehe.modules.job.init;

import io.hehe.modules.job.entity.ScheduleJobEntity;
import io.hehe.modules.job.mapper.ScheduleJobMapper;
import io.hehe.modules.job.utils.ScheduleUtils;
import lombok.AllArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.quartz.CronTrigger;
import org.quartz.Scheduler;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 初始化定时任务数据
 *
 * @author xiaoc
 */
@Component
@AllArgsConstructor
public class JobCommandLineRunner implements CommandLineRunner {
    private final Scheduler scheduler;
    private final ScheduleJobMapper scheduleJobMapper;

    @Override
    public void run(String @NonNull ... args) {
        List<ScheduleJobEntity> scheduleJobList = scheduleJobMapper.selectList(null);
        for (ScheduleJobEntity scheduleJob : scheduleJobList) {
            CronTrigger cronTrigger = ScheduleUtils.getCronTrigger(scheduler, scheduleJob.getId());
            //如果不存在，则创建
            if (cronTrigger == null) {
                ScheduleUtils.createScheduleJob(scheduler, scheduleJob);
            } else {
                ScheduleUtils.updateScheduleJob(scheduler, scheduleJob);
            }
        }
    }
}