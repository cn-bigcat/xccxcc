package io.hehe.modules.sys.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.hehe.admin.annotation.LogOperation;
import io.hehe.common.security.CurrentActor;
import io.hehe.common.utils.Result;
import io.hehe.common.validator.AssertUtils;
import io.hehe.common.validator.ValidatorUtils;
import io.hehe.common.validator.group.AddGroup;
import io.hehe.common.validator.group.DefaultGroup;
import io.hehe.common.validator.group.UpdateGroup;
import io.hehe.modules.sys.dto.SysDeptDTO;
import io.hehe.modules.sys.query.SysDeptQuery;
import io.hehe.modules.sys.service.SysDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 部门管理
 *
 * @author xiaoc
 */
@RestController
@RequestMapping("/sys/dept")
@Tag(name = "部门管理")
@AllArgsConstructor
public class SysDeptController {
    private final SysDeptService sysDeptService;
    private final CurrentActor currentActor;

    @GetMapping("list")
    @Operation(summary = "列表")
    @SaCheckPermission("sys:dept:list")
    public Result<List<SysDeptDTO>> list() {
        List<SysDeptDTO> list = sysDeptService.list(new SysDeptQuery(), currentActor.get());

        return new Result<List<SysDeptDTO>>().ok(list);
    }

    @GetMapping("{id}")
    @Operation(summary = "信息")
    @SaCheckPermission("sys:dept:info")
    public Result<SysDeptDTO> get(@PathVariable("id") Long id) {
        SysDeptDTO data = sysDeptService.get(id);

        return new Result<SysDeptDTO>().ok(data);
    }

    @PostMapping
    @Operation(summary = "保存")
    @LogOperation("保存")
    @SaCheckPermission("sys:dept:save")
    public Result<Void> save(@RequestBody SysDeptDTO dto) {
        //效验数据
        ValidatorUtils.validateEntity(dto, AddGroup.class, DefaultGroup.class);

        sysDeptService.save(dto);

        return new Result<>();
    }

    @PutMapping
    @Operation(summary = "修改")
    @LogOperation("修改")
    @SaCheckPermission("sys:dept:update")
    public Result<Void> update(@RequestBody SysDeptDTO dto) {
        //效验数据
        ValidatorUtils.validateEntity(dto, UpdateGroup.class, DefaultGroup.class);

        sysDeptService.update(dto);

        return new Result<>();
    }

    @DeleteMapping("{id}")
    @Operation(summary = "删除")
    @LogOperation("删除")
    @SaCheckPermission("sys:dept:delete")
    public Result<Void> delete(@PathVariable("id") Long id) {
        //效验数据
        AssertUtils.isNull(id, "id");

        sysDeptService.delete(id);

        return new Result<>();
    }

}

