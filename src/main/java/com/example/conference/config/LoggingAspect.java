package com.example.conference.config;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    @Pointcut("within(com.example.conference.service..*) || within(com.example.conference.controller..*)")
    public void applicationPackagePointcut() {
    }

    @Around("applicationPackagePointcut()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        Logger log = LoggerFactory.getLogger(joinPoint.getTarget().getClass());

        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        log.info("Entering method: {} with arguments: {}", methodName, args);

        try {
            Object result = joinPoint.proceed();
            log.info("Exiting method: {} with result: {}", methodName, result);
            return result;
        } catch (Exception ex) {
            log.error("Exception in method: {} with message: {}", methodName, ex.getMessage(), ex);
            throw ex;
        }
    }
}