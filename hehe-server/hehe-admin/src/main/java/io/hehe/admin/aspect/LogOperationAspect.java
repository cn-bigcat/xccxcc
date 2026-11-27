package io.hehe.admin.aspect;

import io.hehe.admin.annotation.LogOperation;
import io.hehe.common.utils.HttpContextUtils;
import io.hehe.common.utils.IpUtils;
import io.hehe.common.utils.JsonUtils;
import io.hehe.modules.log.entity.SysLogOperationEntity;
import io.hehe.modules.log.enums.OperationStatusEnum;
import io.hehe.modules.log.service.SysLogOperationService;
import io.hehe.modules.sec.user.SecurityUser;
import io.hehe.modules.sec.user.UserDetail;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Optional;

/**
 * 操作日志，切面处理类
 *
 * @author xiaoc
 */
@Aspect
@Component
@AllArgsConstructor
public class LogOperationAspect {
    private final SysLogOperationService sysLogOperationService;

    @Pointcut("@annotation(io.hehe.admin.annotation.LogOperation)")
    public void logPointCut() {

    }

    @Around("logPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();
        try {
            //执行方法
            Object result = point.proceed();

            //执行时长(毫秒)
            long time = System.currentTimeMillis() - beginTime;
            //保存日志
            saveLog(point, time, OperationStatusEnum.SUCCESS.value());

            return result;
        } catch (Exception e) {
            //执行时长(毫秒)
            long time = System.currentTimeMillis() - beginTime;
            //保存日志
            saveLog(point, time, OperationStatusEnum.FAIL.value());

            throw e;
        }
    }

    private void saveLog(ProceedingJoinPoint joinPoint, long time, Integer status) throws Exception {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = joinPoint.getTarget().getClass().getDeclaredMethod(signature.getName(), signature.getParameterTypes());
        LogOperation annotation = method.getAnnotation(LogOperation.class);

        SysLogOperationEntity log = new SysLogOperationEntity();
        if (annotation != null) {
            //注解上的描述
            log.setOperation(annotation.value());
        }

        //登录用户信息
        UserDetail user = SecurityUser.getUser();
        log.setCreatorName(user.getUsername());

        log.setStatus(status);
        log.setRequestTime((int) time);

        //请求相关信息
        HttpServletRequest request = HttpContextUtils.getHttpServletRequest();
        Optional.ofNullable(request).ifPresentOrElse(req -> {
            log.setIp(IpUtils.getIpAddr(req));
            log.setUserAgent(req.getHeader(HttpHeaders.USER_AGENT));
            log.setRequestUri(req.getRequestURI());
            log.setRequestMethod(req.getMethod());
        }, () -> {
            log.setIp("unknown");
            log.setUserAgent("unknown");
            log.setRequestUri("unknown");
            log.setRequestMethod("unknown");
        });

        //请求参数
        Object[] args = joinPoint.getArgs();
        try {
            String params = JsonUtils.toJsonString(args[0]);
            log.setRequestParams(params);
        } catch (Exception e) {

        }

        //保存到DB
        sysLogOperationService.save(log);
    }
}


