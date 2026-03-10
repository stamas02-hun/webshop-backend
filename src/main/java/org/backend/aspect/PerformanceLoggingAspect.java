package org.backend.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j(topic = "performanceLogger")
public class PerformanceLoggingAspect {

	private static final long WARNING_THRESHOLD_MS = 500;

	@Around("execution(* org.backend.controller..*(..))")
	public Object logControllerResponseTime(ProceedingJoinPoint joinPoint) throws Throwable {
		long startTime = System.currentTimeMillis();

		Object result = joinPoint.proceed();

		long executionTime = System.currentTimeMillis() - startTime;

		String className = joinPoint.getTarget().getClass().getSimpleName();
		String methodName = joinPoint.getSignature().getName();

		if (executionTime > WARNING_THRESHOLD_MS) {
			log.warn("[SLOW METHOD]: {}.{} executed in {} ms", className, methodName, executionTime);
		}
		else {
			log.info("{}.{} executed in {} ms", className, methodName, executionTime);
		}

		return result;
	}
}
