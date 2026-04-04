package com.domino.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * 日志配置类
 * 使用AOP实现方法执行日志记录
 */
@Aspect
@Component
public class LogConfig {

    private static final Logger logger = LogManager.getLogger(LogConfig.class);

    /**
     * 定义切入点：匹配所有controller包下的方法
     */
    @Pointcut("execution(* com.domino.controller.*.*(..))")
    public void controllerPointCut() {}

    /**
     * 定义切入点：匹配所有service包下的方法
     */
    @Pointcut("execution(* com.domino.service.*.*(..))")
    public void servicePointCut() {}

    /**
     * 环绕通知：记录方法执行时间和参数
     */
    @Around("controllerPointCut() || servicePointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();
        String methodName = point.getSignature().getName();
        String className = point.getTarget().getClass().getName();
        Object[] args = point.getArgs();

        // 记录方法开始执行的日志
        logger.info("开始执行: {}.{}, 参数: {}", className, methodName, Arrays.toString(args));

        try {
            // 执行原方法
            Object result = point.proceed();

            // 记录方法执行成功的日志
            long endTime = System.currentTimeMillis();
            logger.info("执行成功: {}.{}, 耗时: {}ms, 返回结果: {}", 
                    className, methodName, (endTime - startTime), result);
            
            return result;
        } catch (Exception e) {
            // 记录方法执行异常的日志
            long endTime = System.currentTimeMillis();
            logger.error("执行异常: {}.{}, 耗时: {}ms, 异常信息: {}", 
                    className, methodName, (endTime - startTime), e.getMessage());
            throw e;
        }
    }
}