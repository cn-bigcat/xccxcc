package io.hehe.modules.job.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.hehe.admin.annotation.LogOperation;
import io.hehe.common.constant.Constant;
import io.hehe.common.utils.Result;
import io.hehe.common.validator.ValidatorUtils;
import io.hehe.common.validator.group.AddGroup;
import io.hehe.common.validator.group.DefaultGroup;
import io.hehe.common.validator.group.UpdateGroup;
import io.hehe.modules.job.dto.ScheduleJobDTO;
import io.hehe.modules.job.query.ScheduleJobQuery;
import io.hehe.modules.job.service.ScheduleJobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 定时任务
 *
 * @author xiaoc
 */
@RestController
@RequestMapping("/sys/schedule")
@Tag(name = "定时任务")
@AllArgsConstructor
public class ScheduleJobController {
    private final ScheduleJobService scheduleJobService;

    @GetMapping("page")
    @Operation(summary = "分页")
    @Parameters({
            @Parameter(name = Constant.PAGE, description = "当前页码，从1开始", in = ParameterIn.QUERY, required = true, ref = "int"),
            @Parameter(name = Constant.LIMIT, description = "每页显示记录数", in = ParameterIn.QUERY, required = true, ref = "int"),
            @Parameter(name = Constant.ORDER_FIELD, description = "排序字段", in = ParameterIn.QUERY, ref = "String"),
            @Parameter(name = Constant.ORDER, description = "排序方式，可选值(asc、desc)", in = ParameterIn.QUERY, ref = "String"),
            @Parameter(name = "beanName", description = "beanName", in = ParameterIn.QUERY, ref = "String")
    })
    @SaCheckPermission("sys:schedule:page")
    public Result<Page<ScheduleJobDTO>> page(@Valid ScheduleJobQuery query) {
        Page<ScheduleJobDTO> page = scheduleJobService.page(query);

        return new Result<Page<ScheduleJobDTO>>().ok(page);
    }

    @GetMapping("{id}")
    @Operation(summary = "信息")
    @SaCheckPermission("sys:schedule:info")
    public Result<ScheduleJobDTO> info(@PathVariable Long id) {
        ScheduleJobDTO schedule = scheduleJobService.get(id);

        return new Result<ScheduleJobDTO>().ok(schedule);
    }

    @PostMapping
    @Operation(summary = "保存")
    @LogOperation("保存")
    @SaCheckPermission("sys:schedule:save")
    public Result<Void> save(@RequestBody ScheduleJobDTO dto) {
        ValidatorUtils.validateEntity(dto, AddGroup.class, DefaultGroup.class);

        scheduleJobService.save(dto);

        return new Result<>();
    }

    @PutMapping
    @Operation(summary = "修改")
    @LogOperation("修改")
    @SaCheckPermission("sys:schedule:update")
    public Result<Void> update(@RequestBody ScheduleJobDTO dto) {
        ValidatorUtils.validateEntity(dto, UpdateGroup.class, DefaultGroup.class);

        scheduleJobService.update(dto);

        return new Result<>();
    }

    @DeleteMapping
    @Operation(summary = "删除")
    @LogOperation("删除")
    @SaCheckPermission("sys:schedule:delete")
    public Result<Void> delete(@RequestBody Long[] ids) {
        scheduleJobService.deleteBatch(ids);

        return new Result<>();
    }

    @PutMapping("/run")
    @Operation(summary = "立即执行")
    @LogOperation("立即执行")
    @SaCheckPermission("sys:schedule:run")
    public Result<Void> run(@RequestBody Long[] ids) {
        scheduleJobService.run(ids);

        return new Result<>();
    }

    @PutMapping("/pause")
    @Operation(summary = "暂停")
    @LogOperation("暂停")
    @SaCheckPermission("sys:schedule:pause")
    public Result<Void> pause(@RequestBody Long[] ids) {
        scheduleJobService.pause(ids);

        return new Result<>();
    }

    @PutMapping("/resume")
    @Operation(summary = "恢复")
    @LogOperation("恢复")
    @SaCheckPermission("sys:schedule:resume")
    public Result<Void> resume(@RequestBody Long[] ids) {
        scheduleJobService.resume(ids);

        return new Result<>();
    }

}

