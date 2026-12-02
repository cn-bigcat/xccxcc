package io.hehe.modules.sec.controller;

import cn.dev33.satoken.stp.StpUtil;
import io.hehe.common.constant.Constant;
import io.hehe.common.exception.ErrorCode;
import io.hehe.common.exception.HeheException;
import io.hehe.common.utils.ConvertUtils;
import io.hehe.common.utils.IpUtils;
import io.hehe.common.utils.Result;
import io.hehe.common.validator.AssertUtils;
import io.hehe.common.validator.ValidatorUtils;
import io.hehe.modules.log.entity.SysLogLoginEntity;
import io.hehe.modules.log.enums.LoginOperationEnum;
import io.hehe.modules.log.enums.LoginStatusEnum;
import io.hehe.modules.log.service.SysLogLoginService;
import io.hehe.modules.sec.dto.LoginDTO;
import io.hehe.admin.security.PasswordUtils;
import io.hehe.modules.sec.service.CaptchaService;
import io.hehe.modules.sec.service.LoginAttemptService;
import io.hehe.modules.sec.user.SecurityUser;
import io.hehe.modules.sec.user.UserDetail;
import io.hehe.modules.sys.dto.SysUserDTO;
import io.hehe.modules.sys.enums.UserStatusEnum;
import io.hehe.modules.sys.service.SysAuthorizationService;
import io.hehe.modules.sys.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 登录
 *
 * @author xiaoc
 */
@RestController
@Tag(name = "登录管理")
@AllArgsConstructor
public class LoginController {
    private final SysUserService sysUserService;
    private final SysAuthorizationService authorizationService;
    private final CaptchaService captchaService;
    private final LoginAttemptService loginAttemptService;
    private final SysLogLoginService sysLogLoginService;

    @GetMapping("captcha")
    @Operation(summary = "验证码")
    @Parameter(in = ParameterIn.QUERY, ref = "string", name = "uuid", required = true)
    public void captcha(HttpServletResponse response, String uuid) throws IOException {
        //uuid不能为空
        AssertUtils.isBlank(uuid, ErrorCode.IDENTIFIER_NOT_NULL);

        //生成验证码
        captchaService.create(response, uuid);
    }

    @PostMapping("login")
    @Operation(summary = "登录")
    public Result<Map<String, Object>> login(HttpServletRequest request, @RequestBody LoginDTO login) {
        //效验数据
        ValidatorUtils.validateEntity(login);

        //验证码是否正确
        boolean flag = captchaService.validate(login.getUuid(), login.getCaptcha());
        if (!flag) {
            return new Result<Map<String, Object>>().error(ErrorCode.CAPTCHA_ERROR);
        }

        //账号锁定检查（连续失败防护）
        if (loginAttemptService.isLocked(login.getUsername())) {
            SysLogLoginEntity lockLog = new SysLogLoginEntity();
            lockLog.setOperation(LoginOperationEnum.LOGIN.value());
            lockLog.setCreateDate(new Date());
            lockLog.setIp(IpUtils.getIpAddr(request));
            lockLog.setUserAgent(request.getHeader(HttpHeaders.USER_AGENT));
            lockLog.setStatus(LoginStatusEnum.LOCK.value());
            lockLog.setCreatorName(login.getUsername());
            sysLogLoginService.save(lockLog);

            return new Result<Map<String, Object>>().error(ErrorCode.ACCOUNT_LOCK);
        }

        //用户信息
        SysUserDTO user = sysUserService.getByUsername(login.getUsername());

        SysLogLoginEntity log = new SysLogLoginEntity();
        log.setOperation(LoginOperationEnum.LOGIN.value());
        log.setCreateDate(new Date());
        log.setIp(IpUtils.getIpAddr(request));
        log.setUserAgent(request.getHeader(HttpHeaders.USER_AGENT));

        //用户不存在
        if (user == null) {
            loginAttemptService.onFailure(login.getUsername());

            log.setStatus(LoginStatusEnum.FAIL.value());
            log.setCreatorName(login.getUsername());
            sysLogLoginService.save(log);

            throw new HeheException(ErrorCode.ACCOUNT_PASSWORD_ERROR);
        }

        //密码错误
        if (!PasswordUtils.matches(login.getPassword(), user.getPassword())) {
            loginAttemptService.onFailure(login.getUsername());

            log.setStatus(LoginStatusEnum.FAIL.value());
            log.setCreator(user.getId());
            log.setCreatorName(user.getUsername());
            sysLogLoginService.save(log);

            throw new HeheException(ErrorCode.ACCOUNT_PASSWORD_ERROR);
        }

        //账号停用
        if (user.getStatus() == UserStatusEnum.DISABLE.value()) {
            log.setStatus(LoginStatusEnum.LOCK.value());
            log.setCreator(user.getId());
            log.setCreatorName(user.getUsername());
            sysLogLoginService.save(log);

            throw new HeheException(ErrorCode.ACCOUNT_DISABLE);
        }

        //登录成功：建立 Sa-Token 会话并写入用户模型
        loginAttemptService.onSuccess(login.getUsername());
        UserDetail userDetail = ConvertUtils.sourceToTarget(user, UserDetail.class);
        userDetail.setDeptIdList(authorizationService.getDataScopeList(user.getId()));

        StpUtil.login(user.getId());
        StpUtil.getSession().set(Constant.SESSION_USER_KEY, userDetail);

        log.setStatus(LoginStatusEnum.SUCCESS.value());
        log.setCreator(user.getId());
        log.setCreatorName(user.getUsername());
        sysLogLoginService.save(log);

        //返回 token（保持前端契约：data.token + data.expire）
        Map<String, Object> map = new HashMap<>(2);
        map.put(Constant.TOKEN_HEADER, StpUtil.getTokenValue());
        map.put("expire", Constant.TOKEN_EXPIRE);
        return new Result<Map<String, Object>>().ok(map);
    }

    @PostMapping("logout")
    @Operation(summary = "退出")
    public Result<Void> logout(HttpServletRequest request) {
        UserDetail user = SecurityUser.getUser();

        //注销会话
        StpUtil.logout();

        //用户信息
        SysLogLoginEntity log = new SysLogLoginEntity();
        log.setOperation(LoginOperationEnum.LOGOUT.value());
        log.setIp(IpUtils.getIpAddr(request));
        log.setUserAgent(request.getHeader(HttpHeaders.USER_AGENT));
        log.setStatus(LoginStatusEnum.SUCCESS.value());
        log.setCreator(user.getId());
        log.setCreatorName(user.getUsername());
        log.setCreateDate(new Date());
        sysLogLoginService.save(log);

        return new Result<>();
    }

}
