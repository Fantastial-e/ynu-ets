package com.ynu.ets.aspect;

import cn.hutool.core.annotation.AnnotationUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.json.JSONUtil;
import com.ynu.ets.entity.SysLog;
import com.ynu.ets.repository.SysLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;


@Aspect
@Component
public class LogAspect {

    @Autowired
    private SysLogRepository sysLogRepository;

    private static final ThreadLocal<Long> TIME_THREADLOCAL = new ThreadLocal<>();

    @Pointcut("@annotation(com.ynu.ets.aspect.Log)")
    public void logPointCut() {}

    @Before("logPointCut()")
    public void doBefore() {
        TIME_THREADLOCAL.set(System.currentTimeMillis());
    }

    @AfterReturning(pointcut = "logPointCut()", returning = "jsonResult")
    public void doAfterReturning(JoinPoint joinPoint, Object jsonResult) {
        handleLog(joinPoint, null, jsonResult);
    }

    @AfterThrowing(value = "logPointCut()", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, Exception e) {
        handleLog(joinPoint, e, null);
    }

    protected void handleLog(final JoinPoint joinPoint, final Exception e, Object jsonResult) {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) return;
            HttpServletRequest request = attributes.getRequest();

            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();

            Log controllerLog = AnnotationUtil.getAnnotation(method, Log.class);

            SysLog sysLog = new SysLog();
            sysLog.setStatus(e == null ? 0 : 1); // 0: 成功, 1: 失败

            sysLog.setOperIp(JakartaServletUtil.getClientIP(request));
            sysLog.setOperUrl(request.getRequestURI());
            sysLog.setRequestMethod(request.getMethod());
            sysLog.setOperTime(LocalDateTime.now());

            if (TIME_THREADLOCAL.get() != null) {
                sysLog.setCostTime(System.currentTimeMillis() - TIME_THREADLOCAL.get());
            }

            if (e != null) {
                sysLog.setErrorMsg(e.getMessage());
            }

            if (controllerLog != null) {
                sysLog.setTitle(controllerLog.title());
                sysLog.setBusinessType(controllerLog.businessType());
            }

            sysLog.setMethod(joinPoint.getTarget().getClass().getName() + "." + method.getName() + "()");

            sysLog.setOperParam(JSONUtil.toJsonStr(request.getParameterMap()));
            if (jsonResult != null) {
                sysLog.setJsonResult(JSONUtil.toJsonStr(jsonResult));
            }
            sysLog.setOperName("SystemAdmin"); 

            sysLogRepository.save(sysLog);

        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            TIME_THREADLOCAL.remove();
        }
    }
}