package com.smartparkassetmanagementsystem.aspect;

import com.smartparkassetmanagementsystem.common.UserContext;
import com.smartparkassetmanagementsystem.entity.SysLog;
import com.smartparkassetmanagementsystem.mapper.SysLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

/**
 * 操作日志AOP切面
 */
@Slf4j
@Aspect
@Component
public class LogAspect {

    private final SysLogMapper logMapper;

    public LogAspect(SysLogMapper logMapper) {
        this.logMapper = logMapper;
    }

    /**
     * 定义切点：所有Controller方法
     */
    @Pointcut("execution(* com.smartparkassetmanagementsystem.controller.*.*(..))")
    public void logPointcut() {
    }

    /**
     * 环绕通知：记录操作日志
     */
    @Around("logPointcut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();
        SysLog log = new SysLog();
        
        try {
            // 获取请求信息
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                log.setMethod(request.getMethod() + " " + request.getRequestURI());
                log.setIp(getIpAddress(request));
                
                // 获取请求参数
                Object[] args = point.getArgs();
                if (args != null && args.length > 0) {
                    String params = null;
                    for (Object arg : args) {
                        if (arg == null) {
                            continue;
                        }
                        // 过滤掉不需要记录的对象类型
                        if (arg instanceof HttpServletRequest) {
                            continue;
                        }
                        params = String.valueOf(arg);
                        break;
                    }
                    log.setParams(params);
                }
            }

            // 获取用户信息
            Long userId = UserContext.getCurrentUserId();
            String username = UserContext.getCurrentUsername();
            log.setUserId(userId);
            log.setUsername(username != null ? username : "anonymous");

            // 获取操作类型
            String className = point.getTarget().getClass().getName();
            String methodName = point.getSignature().getName();
            log.setOperation(className + "." + methodName);

            // 执行方法
            Object result = point.proceed();

            // 记录成功日志
            log.setStatus(1);
            long duration = System.currentTimeMillis() - startTime;
            log.setDuration(duration);
            log.setCreateTime(LocalDateTime.now());

            // 保存日志
            logMapper.insert(log);

            return result;
        } catch (Exception e) {
            // 记录失败日志
            log.setStatus(0);
            log.setErrorMsg(e.getMessage());
            long duration = System.currentTimeMillis() - startTime;
            log.setDuration(duration);
            log.setCreateTime(LocalDateTime.now());
            logMapper.insert(log);
            
            throw e;
        }
    }

    /**
     * 获取IP地址
     */
    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}

