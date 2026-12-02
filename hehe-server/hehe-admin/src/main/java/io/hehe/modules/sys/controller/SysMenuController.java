package io.hehe.modules.sys.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.hehe.admin.annotation.LogOperation;
import io.hehe.common.exception.ErrorCode;
import io.hehe.common.utils.Result;
import io.hehe.common.validator.AssertUtils;
import io.hehe.common.validator.ValidatorUtils;
import io.hehe.common.validator.group.DefaultGroup;
import io.hehe.common.security.CurrentActor;
import io.hehe.modules.sys.service.SysAuthorizationService;
import io.hehe.modules.sys.dto.SysMenuDTO;
import io.hehe.modules.sys.enums.MenuTypeEnum;
import io.hehe.modules.sys.service.SysMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * 菜单管理
 *
 * @author xiaoc
 */
@RestController
@RequestMapping("/sys/menu")
@Tag(name = "菜单管理")
@AllArgsConstructor
public class SysMenuController {
    private final SysMenuService sysMenuService;
    private final SysAuthorizationService authorizationService;
    private final CurrentActor currentActor;

    @GetMapping("nav")
    @Operation(summary = "导航")
    public Result<List<SysMenuDTO>> nav() {
        List<SysMenuDTO> list = sysMenuService.getUserMenuList(currentActor.get(), MenuTypeEnum.MENU.value());

        return new Result<List<SysMenuDTO>>().ok(list);
    }

    @GetMapping("permissions")
    @Operation(summary = "权限标识")
    public Result<Set<String>> permissions() {
        CurrentActor.Actor actor = currentActor.get();
        Set<String> set = authorizationService.getUserPermissions(actor.id(), actor.superAdmin());

        return new Result<Set<String>>().ok(set);
    }

    @GetMapping("list")
    @Operation(summary = "列表")
    @Parameter(name = "type", description = "菜单类型 0：菜单 1：按钮  null：全部", in = ParameterIn.QUERY, ref = "int")
    @SaCheckPermission("sys:menu:list")
    public Result<List<SysMenuDTO>> list(Integer type) {
        List<SysMenuDTO> list = sysMenuService.getAllMenuList(type);

        return new Result<List<SysMenuDTO>>().ok(list);
    }

    @GetMapping("{id}")
    @Operation(summary = "信息")
    @SaCheckPermission("sys:menu:info")
    public Result<SysMenuDTO> get(@PathVariable Long id) {
        SysMenuDTO data = sysMenuService.get(id);

        return new Result<SysMenuDTO>().ok(data);
    }

    @PostMapping
    @Operation(summary = "保存")
    @LogOperation("保存")
    @SaCheckPermission("sys:menu:save")
    public Result<Void> save(@RequestBody SysMenuDTO dto) {
        //效验数据
        ValidatorUtils.validateEntity(dto, DefaultGroup.class);

        sysMenuService.save(dto);

        return new Result<>();
    }

    @PutMapping
    @Operation(summary = "修改")
    @LogOperation("修改")
    @SaCheckPermission("sys:menu:update")
    public Result<Void> update(@RequestBody SysMenuDTO dto) {
        //效验数据
        ValidatorUtils.validateEntity(dto, DefaultGroup.class);

        sysMenuService.update(dto);

        return new Result<>();
    }

    @DeleteMapping("{id}")
    @Operation(summary = "删除")
    @LogOperation("删除")
    @SaCheckPermission("sys:menu:delete")
    public Result<Void> delete(@PathVariable Long id) {
        //效验数据
        AssertUtils.isNull(id, "id");

        //判断是否有子菜单或按钮
        List<SysMenuDTO> list = sysMenuService.getListPid(id);
        if (!list.isEmpty()) {
            return new Result<Void>().error(ErrorCode.SUB_MENU_EXIST);
        }

        sysMenuService.delete(id);

        return new Result<>();
    }

    @GetMapping("select")
    @Operation(summary = "角色菜单权限")
    @SaCheckPermission("sys:menu:select")
    public Result<List<SysMenuDTO>> select() {
        List<SysMenuDTO> list = sysMenuService.getUserMenuList(currentActor.get(), null);

        return new Result<List<SysMenuDTO>>().ok(list);
    }
}

