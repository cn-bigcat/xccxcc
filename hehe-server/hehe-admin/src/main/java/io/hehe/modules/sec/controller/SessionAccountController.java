package io.hehe.modules.sec.controller;

import io.hehe.admin.annotation.LogOperation;
import io.hehe.admin.security.PasswordUtils;
import io.hehe.common.exception.ErrorCode;
import io.hehe.common.utils.ConvertUtils;
import io.hehe.common.utils.Result;
import io.hehe.common.validator.ValidatorUtils;
import io.hehe.modules.sec.user.SecurityUser;
import io.hehe.modules.sec.user.UserDetail;
import io.hehe.modules.sys.dto.PasswordDTO;
import io.hehe.modules.sys.dto.SysUserDTO;
import io.hehe.modules.sys.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sys/user")
@Tag(name = "用户管理")
@AllArgsConstructor
public class SessionAccountController {
    private final SysUserService sysUserService;

    @GetMapping("info")
    @Operation(summary = "登录用户信息")
    public Result<SysUserDTO> info() {
        SysUserDTO data = ConvertUtils.sourceToTarget(SecurityUser.getUser(), SysUserDTO.class);
        return new Result<SysUserDTO>().ok(data);
    }

    @PutMapping("password")
    @Operation(summary = "修改密码")
    @LogOperation("修改密码")
    public Result<Void> password(@RequestBody PasswordDTO dto) {
        ValidatorUtils.validateEntity(dto);
        UserDetail user = SecurityUser.getUser();
        if (!PasswordUtils.matches(dto.getPassword(), user.getPassword())) {
            return new Result<Void>().error(ErrorCode.PASSWORD_ERROR);
        }
        sysUserService.updatePassword(user.getId(), dto.getNewPassword());
        return new Result<>();
    }
}
