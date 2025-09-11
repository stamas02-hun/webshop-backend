package org.backend.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.backend.payload.request.RegisterRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j(topic = "fileLogger")
public class LoggingAspectRegisterUser {

	@Around("execution(* org.backend.controller.AuthController.register(..)) && args(registerRequest)")
	public Object logAroundRegisterUser(ProceedingJoinPoint joinPoint, RegisterRequest registerRequest) throws Throwable {
		log.info("Incoming request: {}, username: '{}', email: '{}'", joinPoint.getSignature().getName(), registerRequest.getUsername(), registerRequest.getEmail());

		Object result = joinPoint.proceed();

		if (result instanceof ResponseEntity<?> response) {
			if (response.getStatusCode().equals(HttpStatus.OK)) {
				log.info("Successfully registered user with username: '{}' and email: '{}'", registerRequest.getUsername(), registerRequest.getEmail());
			}
		}

		return result;
	}
}