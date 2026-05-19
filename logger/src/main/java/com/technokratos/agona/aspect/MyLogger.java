package com.technokratos.agona.aspect;


import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.MDC;
import java.util.Arrays;


@Aspect
public class MyLogger {

    private final Logger logger;

    public MyLogger(Logger logger) {
        this.logger = logger;
    }


    @Pointcut("@within(org.springframework.web.bind.annotation.RestController) && !@within(com.technokratos.agona.annotation.NoLogging) && execution(public * *(..))")
    public void allControllerMethods() {}

    @Pointcut("@within(org.springframework.stereotype.Service) && !@within(com.technokratos.agona.annotation.NoLogging) && execution(public * *(..))")
    public void allServiceMethods() {}

    @Pointcut("@within(org.springframework.stereotype.Repository) && !@within(com.technokratos.agona.annotation.NoLogging) && execution(public * *(..))")
    public void allRepositoryMethods() {}

    @Around("allServiceMethods()")
    public Object beforeServiceMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            String methodName = joinPoint.getSignature().getName();
            String realClass = joinPoint.getTarget().getClass().getName();
            MDC.put("realClass",realClass);
            MDC.put("module","service");
            logger.debug("{} has args: {}", methodName, Arrays.toString(joinPoint.getArgs()));
            Object result = joinPoint.proceed();
            MDC.put("realClass",realClass);
            MDC.put("module","service");
            logger.debug("{} returned {}", methodName, result);
            return result;
        } finally {
            MDC.clear();
        }
    }

    @Around("allControllerMethods()")
    public Object aroundControllerMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            String methodName = joinPoint.getSignature().getName();
            String realClass = joinPoint.getTarget().getClass().getName();
            MDC.put("realClass",realClass);
            MDC.put("module","controller");
            logger.info("{} request is {}", methodName, Arrays.toString(joinPoint.getArgs()));
            Object result = joinPoint.proceed();
            MDC.put("realClass",realClass);
            MDC.put("module","controller");
            logger.info("{} response is {}", methodName, result);
            return result;
        } finally {
            MDC.clear();
        }
    }

    @Around("allRepositoryMethods()")
    public Object aroundAllRepositoryMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            String methodName = joinPoint.getSignature().getName();
            String realClass = joinPoint.getTarget().getClass().getName();
            MDC.put("realClass",realClass);
            MDC.put("module","repository");
            logger.debug("{} has args: {}", methodName, Arrays.toString(joinPoint.getArgs()));
            long start =  System.currentTimeMillis();
            Object result = joinPoint.proceed();
            long end = System.currentTimeMillis();
            MDC.put("realClass",realClass);
            MDC.put("module","repository");
            logger.debug("{} returned {} for {}ms", methodName, result,  end-start);
            return result;
        } finally {
            MDC.clear();
        }
    }
}
