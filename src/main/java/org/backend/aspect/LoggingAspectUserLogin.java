package org.backend.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.backend.payload.request.LoginRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j(topic = "fileLogger")
public class LoggingAspectUserLogin {

	@Around("execution(* org.backend.controller.AuthController.login(..)) && args(loginRequest)")
	public Object logAroundUserLogin(ProceedingJoinPoint joinPoint, LoginRequest loginRequest) throws Throwable {
		log.info("Incoming request: {} for user: '{}'", joinPoint.getSignature().getName(), loginRequest.getUsername());

		Object result = joinPoint.proceed();

		if (result instanceof ResponseEntity<?> response) {
			if (response.getStatusCode().equals(HttpStatus.OK)) {
				log.info("User: '{}' successfully logged in", loginRequest.getUsername());
			}
		}

		return result;
	}
}
