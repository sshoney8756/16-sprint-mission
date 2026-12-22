package com.sprint.mission.discodeit.aop;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Aspect
@Component
public class ApiLoggingAspect {
    @Around("execution(* com.sprint.mission.discodeit.controller..*(..))")
    public Object logApi(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = (attributes != null) ? attributes.getRequest() : null;
        HttpServletResponse response = (attributes != null) ? attributes.getResponse() : null;

        String method = (request != null) ? request.getMethod() : "UNKNOWN";
        String uri = (request != null) ? request.getRequestURI() : "UNKNOWN";

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            int status = (response != null) ? response.getStatus() : 200;

            log.info("[API] 요청 완료 - method={}, uri={}, status={}, duration={}ms", method, uri,
                    status, duration);
            return result;

        } catch (Throwable e) {
            long duration = System.currentTimeMillis() - startTime;
            log.debug("[API] 요청 실패 - method={}, uri={}, exception={}, message={}, duration={}ms",
                    method, uri, e.getClass().getSimpleName(), e.getMessage(), duration);
            throw e;
        }
    }
}
