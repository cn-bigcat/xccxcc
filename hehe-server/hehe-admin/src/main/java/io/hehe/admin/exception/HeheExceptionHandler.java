package io.hehe.admin.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.hutool.core.map.MapUtil;
import io.hehe.common.exception.ErrorCode;
import io.hehe.common.exception.ExceptionUtils;
import io.hehe.common.exception.HeheException;
import io.hehe.common.utils.HttpContextUtils;
import io.hehe.common.utils.IpUtils;
import io.hehe.common.utils.JsonUtils;
import io.hehe.common.utils.Result;
import io.hehe.modules.log.entity.SysLogErrorEntity;
import io.hehe.modules.log.service.SysLogErrorService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.Objects;


/**
 * 异常处理器
 *
 * @author xiaoc
 * @since 1.0.0
 */
@Slf4j
@RestControllerAdvice
@AllArgsConstructor
public class HeheExceptionHandler {
    private final SysLogErrorService sysLogErrorService;

    /**
     * 处理自定义异常
     */
    @ExceptionHandler(HeheException.class)
    public Result<Void> handleHeheException(HeheException ex) {
        return new Result<Void>().error(ex.getCode(), ex.getMsg());
    }

    /**
     * 未登录（Sa-Token）
     */
    @ExceptionHandler(NotLoginException.class)
    public Result<Void> handleNotLoginException(NotLoginException ex) {
        return new Result<Void>().error(ErrorCode.UNAUTHORIZED);
    }

    /**
     * 权限不足（Sa-Token）
     */
    @ExceptionHandler(NotPermissionException.class)
    public Result<Void> handleNotPermissionException(NotPermissionException ex) {
        return new Result<Void>().error(ErrorCode.FORBIDDEN);
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public Result<Void> handleDuplicateKeyException(DuplicateKeyException ex) {
        return new Result<Void>().error(ErrorCode.DB_RECORD_EXISTS);
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception ex) {
        log.error(ex.getMessage(), ex);

        saveLog(ex);

        return new Result<Void>().error();
    }

    /**
     * 保存异常日志
     */
    private void saveLog(Exception ex) {
        SysLogErrorEntity log = new SysLogErrorEntity();

        //请求相关信息
        HttpServletRequest request = HttpContextUtils.getHttpServletRequest();
        log.setIp(IpUtils.getIpAddr(request));
        log.setUserAgent(Objects.requireNonNull(request,"request is null").getHeader(HttpHeaders.USER_AGENT));
        log.setRequestUri(request.getRequestURI());
        log.setRequestMethod(request.getMethod());
        Map<String, String> params = HttpContextUtils.getParameterMap(request);
        if (MapUtil.isNotEmpty(params)) {
            log.setRequestParams(JsonUtils.toJsonString(params));
        }

        //异常信息
        log.setErrorInfo(ExceptionUtils.getErrorStackTrace(ex));

        //保存
        sysLogErrorService.save(log);
    }
}

