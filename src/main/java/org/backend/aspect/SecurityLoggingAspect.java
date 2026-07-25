package org.backend.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.backend.aspect.utils.RequestUtils;
import org.backend.model.ERole;
import org.backend.payload.response.JwtResponse;
import org.backend.payload.response.Response;
import org.backend.payload.response.UserDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j(topic = "securityLogger")
public class SecurityLoggingAspect {

	/* Registration */
	@AfterReturning(pointcut = "execution(* org.backend.service.UserService.registerUser(..))", returning = "result")
	public void logAfterUserRegister(UserDTO result) {
		String ip = RequestUtils.getClientIp();
		log.info("Successful user registration: UserID={}, IP={}", result.userId(), ip);
	}

	@AfterThrowing(pointcut = "execution(* org.backend.service.UserService.registerUser(..))", throwing = "exception")
	public void logAfterUnsuccessfulUserRegister(Exception exception) {
		String ip = RequestUtils.getClientIp();
		log.warn("Failed user registration: Reason={}, IP={}", exception.getMessage(), ip);
	}

	/* Login */
	@AfterReturning(pointcut = "execution(* org.backend.controller.AuthController.login(..))", returning = "result")
	public void logAfterUserLogin(Object result) {
		if (result instanceof ResponseEntity<?> response && response.getBody() instanceof JwtResponse jwtResponse) {
			String ip = RequestUtils.getClientIp();
			log.info("Successful user login: Username={}, IP={}", jwtResponse.getUsername(), ip);
		}
	}

	/* Role changes */
	@AfterReturning(pointcut = "execution(* org.backend.service.UserService.grantRole(..)) && args(userId, role)", returning = "result", argNames = "userId, role, result")
	public void logAfterRoleAssigned(Long userId, ERole role, Response result) {
		if (result.getStatus() == HttpStatus.OK) {
			log.info("Role granted: AdminID={}, UserID={}, Role={}, IP={}", RequestUtils.getActorId(), userId, role.name(), RequestUtils.getClientIp());
		}
	}

	@AfterReturning(pointcut = "execution(* org.backend.service.UserService.revokeRole(..)) && args(userId, role)", returning = "result", argNames = "userId, role, result")
	public void logAfterRoleRevoked(Long userId, ERole role, Response result) {
		if (result.getStatus() == HttpStatus.OK) {
			log.info("Role revoked: AdminID={}, UserID={}, Role={}, IP={}", RequestUtils.getActorId(), userId, role.name(), RequestUtils.getClientIp());
		}
	}

	/* User deletion */
	@AfterReturning(pointcut = "execution(* org.backend.service.UserService.deleteUser(..)) && args(userId)", returning = "result", argNames = "userId, result")
	public void logAfterUserDelete(Long userId, Response result) {
		if (result.getStatus() == HttpStatus.OK) {
			log.info("User deleted: AdminID={} UserID={}, IP={}", RequestUtils.getActorId(), userId, RequestUtils.getClientIp());
		}
	}
}
