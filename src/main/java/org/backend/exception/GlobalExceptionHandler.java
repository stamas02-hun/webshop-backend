package org.backend.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.backend.payload.response.Response;
import org.postgresql.util.PSQLException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j(topic = "fileLogger")
public class GlobalExceptionHandler {

	@ExceptionHandler(PSQLException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	private Response handlePSQLException(PSQLException e, HttpServletRequest request) {
		Response response = new Response(HttpStatus.BAD_REQUEST, e.getMessage());
		String errorMessage = "@" + request.getRequestURI() + " - " + e.getMessage();
		log.error(errorMessage);
		return response;
	}

	@ExceptionHandler(RoleNotFoundException.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	private Response handleRoleNotFoundException(RoleNotFoundException e, HttpServletRequest request) {
		Response response = new Response(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		String errorMessage = "@" + request.getRequestURI() + " - " + e.getMessage();
		log.error(errorMessage);
		return response;
	}

	@ExceptionHandler(UserNotFoundException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	private Response handleUserNotFoundException(UserNotFoundException e, HttpServletRequest request) {
		Response response = new Response(HttpStatus.BAD_REQUEST, e.getMessage());
		String errorMessage = "@" + request.getRequestURI() + " - " + e.getMessage();
		log.error(errorMessage);
		return response;
	}
}
