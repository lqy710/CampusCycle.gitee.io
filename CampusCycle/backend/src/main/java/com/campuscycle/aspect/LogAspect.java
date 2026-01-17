package com.campuscycle.aspect;

import com.campuscycle.entity.SystemLog;
import com.campuscycle.service.SystemLogService;
import com.campuscycle.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * 日志记录切面
 */
@Aspect
@Component
public class LogAspect {

    private static final Logger logger = LoggerFactory.getLogger(LogAspect.class);

    @Autowired
    private SystemLogService systemLogService;

    @Autowired
    private JwtUtils jwtUtils;

    // 记录请求开始时间
    private ThreadLocal<Long> startTime = new ThreadLocal<>();

    // 定义切点：拦截所有controller层的方法
    @Pointcut("execution(* com.campuscycle.controller.*.*(..))")
    public void controllerPointcut() {
    }

    // 定义切点：拦截所有service层的方法
    @Pointcut("execution(* com.campuscycle.service.*.*(..))")
    public void servicePointcut() {
    }

    /**
     * 方法执行前记录开始时间
     * @param joinPoint 连接点
     */
    @Before("controllerPointcut()")
    public void doBefore(JoinPoint joinPoint) {
        startTime.set(System.currentTimeMillis());
    }

    /**
     * 方法执行后记录日志
     * @param joinPoint 连接点
     * @param result 返回结果
     */
    @AfterReturning(pointcut = "controllerPointcut()", returning = "result")
    public void doAfterReturning(JoinPoint joinPoint, Object result) {
        try {
            // 获取HttpServletRequest
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

            // 获取方法签名
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();

            // 获取请求参数
            Map<String, Object> paramMap = getParamMap(joinPoint);

            // 获取IP地址
            String ip = getIpAddress(request);

            // 获取用户信息
            String token = request.getHeader("Authorization");
            Long userId = null;
            String userName = "anonymous";
            if (token != null && token.startsWith("Bearer ")) {
                try {
                    token = token.substring(7);
                    userId = jwtUtils.getUserIdFromToken(token);
                    userName = jwtUtils.getUsernameFromToken(token);
                } catch (Exception e) {
                    // 解析token失败，使用默认值
                    logger.error("解析token失败：{}", e.getMessage());
                }
            }

            // 计算执行时间
            long executionTime = System.currentTimeMillis() - startTime.get();

            // 构建日志内容
            String content = String.format("用户 %s 执行了 %s 方法，耗时 %d ms", userName, method.getName(), executionTime);

            // 记录操作日志
            SystemLog log = new SystemLog();
            log.setLogType("operation");
            log.setContent(content);
            log.setUserId(userId);
            log.setUserName(userName);
            log.setIp(ip);
            log.setMethod(method.getName());
            log.setParams(paramMap.toString());
            log.setExecutionTime(executionTime);

            // 异步保存日志（避免影响主流程）
            new Thread(() -> {
                try {
                    systemLogService.saveLog(log);
                } catch (Exception e) {
                    logger.error("保存日志失败：{}", e.getMessage());
                }
            }).start();

        } catch (Exception e) {
            logger.error("记录日志失败：{}", e.getMessage());
        } finally {
            // 清除线程本地变量
            startTime.remove();
        }
    }

    /**
     * 方法执行异常时记录错误日志
     * @param joinPoint 连接点
     * @param exception 异常信息
     */
    @AfterThrowing(pointcut = "controllerPointcut() || servicePointcut()", throwing = "exception")
    public void doAfterThrowing(JoinPoint joinPoint, Exception exception) {
        try {
            // 获取HttpServletRequest
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = attributes != null ? attributes.getRequest() : null;

            // 获取方法签名
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();

            // 获取请求参数
            Map<String, Object> paramMap = getParamMap(joinPoint);

            // 获取IP地址
            String ip = request != null ? getIpAddress(request) : "unknown";

            // 构建日志内容
            String content = String.format("方法 %s 执行失败：%s", method.getName(), exception.getMessage());

            // 记录错误日志
            SystemLog log = new SystemLog();
            log.setLogType("error");
            log.setContent(content);
            log.setIp(ip);
            log.setMethod(method.getName());
            log.setParams(paramMap.toString());
            log.setErrorDetail(getExceptionDetail(exception));

            // 异步保存日志（避免影响主流程）
            new Thread(() -> {
                try {
                    systemLogService.saveLog(log);
                } catch (Exception e) {
                    logger.error("保存错误日志失败：{}", e.getMessage());
                }
            }).start();

        } catch (Exception e) {
            logger.error("记录错误日志失败：{}", e.getMessage());
        }
    }

    /**
     * 获取请求参数
     * @param joinPoint 连接点
     * @return 请求参数Map
     */
    private Map<String, Object> getParamMap(JoinPoint joinPoint) {
        Map<String, Object> paramMap = new HashMap<>();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] paramNames = signature.getParameterNames();
        Object[] paramValues = joinPoint.getArgs();

        if (paramNames != null && paramNames.length > 0) {
            for (int i = 0; i < paramNames.length; i++) {
                // 跳过HttpServletRequest等特殊参数
                if (paramValues[i] != null && !paramValues[i].getClass().getName().startsWith("jakarta.servlet")
                        && !paramValues[i].getClass().getName().startsWith("org.springframework.web")) {
                    paramMap.put(paramNames[i], paramValues[i]);
                }
            }
        }
        return paramMap;
    }

    /**
     * 获取IP地址
     * @param request HttpServletRequest
     * @return IP地址
     */
    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 对于通过多个代理的情况，第一个IP为客户端真实IP，多个IP按照','分割
        if (ip != null && ip.contains("")) {
            ip = ip.split(",")[0];
        }
        return ip;
    }

    /**
     * 获取异常详情
     * @param exception 异常
     * @return 异常详情字符串
     */
    private String getExceptionDetail(Exception exception) {
        StringBuilder sb = new StringBuilder();
        sb.append(exception.getClass().getName()).append(": ").append(exception.getMessage()).append("\n");
        for (StackTraceElement element : exception.getStackTrace()) {
            sb.append("    at ").append(element.toString()).append("\n");
        }
        return sb.toString();
    }
}
