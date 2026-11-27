package io.hehe.modules.log.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.hehe.admin.annotation.LogOperation;
import io.hehe.admin.utils.ExcelUtils;
import io.hehe.common.constant.Constant;
import io.hehe.common.utils.Result;
import io.hehe.modules.log.dto.SysLogLoginDTO;
import io.hehe.modules.log.excel.SysLogLoginExcel;
import io.hehe.modules.log.query.SysLogLoginQuery;
import io.hehe.modules.log.service.SysLogLoginService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * 登录日志
 *
 * @author xiaoc
 * @since 1.0.0
 */
@RestController
@RequestMapping("sys/log/login")
@Tag(name = "登录日志")
@AllArgsConstructor
public class SysLogLoginController {
    private final SysLogLoginService sysLogLoginService;

    @GetMapping("page")
    @Operation(summary = "分页")
    @Parameters({
            @Parameter(name = Constant.PAGE, description = "当前页码，从1开始", in = ParameterIn.QUERY, required = true, ref = "int"),
            @Parameter(name = Constant.LIMIT, description = "每页显示记录数", in = ParameterIn.QUERY, required = true, ref = "int"),
            @Parameter(name = Constant.ORDER_FIELD, description = "排序字段", in = ParameterIn.QUERY, ref = "String"),
            @Parameter(name = Constant.ORDER, description = "排序方式，可选值(asc、desc)", in = ParameterIn.QUERY, ref = "String"),
            @Parameter(name = "status", description = "状态  0：失败    1：成功    2：账号已锁定", in = ParameterIn.QUERY, ref = "int"),
            @Parameter(name = "creatorName", description = "用户名", in = ParameterIn.QUERY, ref = "String")
    })
    @SaCheckPermission("sys:log:login")
    public Result<Page<SysLogLoginDTO>> page(@Valid SysLogLoginQuery query) {
        Page<SysLogLoginDTO> page = sysLogLoginService.page(query);

        return new Result<Page<SysLogLoginDTO>>().ok(page);
    }

    @GetMapping("export")
    @Operation(summary = "导出")
    @LogOperation("导出")
    @Parameters({
            @Parameter(name = "status", description = "状态  0：失败    1：成功    2：账号已锁定", in = ParameterIn.QUERY, ref = "int"),
            @Parameter(name = "creatorName", description = "用户名", in = ParameterIn.QUERY, ref = "String")
    })
    @SaCheckPermission("sys:log:login")
    public void export(SysLogLoginQuery query, HttpServletResponse response) throws Exception {
        List<SysLogLoginDTO> list = sysLogLoginService.list(query);

        ExcelUtils.exportExcelToTarget(response, null, "登录日志", list, SysLogLoginExcel.class);

    }

}

