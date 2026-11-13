package org.backend.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.backend.payload.response.ErrorResponse;
import org.backend.payload.response.RegisterResponse;
import org.backend.payload.response.Response;
import org.hibernate.exception.ConstraintViolationException;
import org.postgresql.util.PSQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j(topic = "errorLogger")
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
	@ResponseStatus(HttpStatus.NOT_FOUND)
	private Response handleUserNotFoundException(UserNotFoundException e, HttpServletRequest request) {
		Response response = new Response(HttpStatus.NOT_FOUND, e.getMessage());
		String errorMessage = "@" + request.getRequestURI() + " - " + e.getMessage();
		log.error(errorMessage);
		return response;
	}

	@ExceptionHandler(ProductNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	private ResponseEntity<String> handleProductNotFoundException(ProductNotFoundException e, HttpServletRequest request) {
		String errorMessage = "@" + request.getRequestURI() + " - " + e.getMessage();
		log.error(errorMessage);
		return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(PictureNotFoundException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	private Response handlePictureNotFoundException(PictureNotFoundException e, HttpServletRequest request) {
		Response response = new Response(HttpStatus.BAD_REQUEST, e.getMessage());
		String errorMessage = "@" + request.getRequestURI() + " - " + e.getMessage();
		log.error(errorMessage);
		return response;
	}

	@ExceptionHandler(BrandNotFoundException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	private Response handleBrandNotFoundException(BrandNotFoundException e, HttpServletRequest request) {
		Response response = new Response(HttpStatus.BAD_REQUEST, e.getMessage());
		String errorMessage = "@" + request.getRequestURI() + " - " + e.getMessage();
		log.error(errorMessage);
		return response;
	}

	@ExceptionHandler(CategoryNotFoundException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	private Response handleCategoryNotFoundException(CategoryNotFoundException e, HttpServletRequest request) {
		Response response = new Response(HttpStatus.BAD_REQUEST, e.getMessage());
		String errorMessage = "@" + request.getRequestURI() + " - " + e.getMessage();
		log.error(errorMessage);
		return response;
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	private ResponseEntity<RegisterResponse> handleDataIntegrityViolationException(DataIntegrityViolationException e, HttpServletRequest request) {
		Throwable cause = e.getCause();
		RegisterResponse response;

		if (cause instanceof ConstraintViolationException ex) {
			switch (ex.getConstraintName()) {
				case "users_username_key":
					return new ResponseEntity<>(new RegisterResponse("Username is already taken!", "usernameInput"), HttpStatus.BAD_REQUEST);
				case "users_email_key":
					return new ResponseEntity<>(new RegisterResponse("E-mail address is already registered!", "emailInput"), HttpStatus.BAD_REQUEST);
				case null:
				default: break;
			}
		}

		return new ResponseEntity<>(new RegisterResponse("Unknown error!", null), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(InvalidQuantityException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	private ResponseEntity<String> handleInvalidQuantityException(InvalidQuantityException e, HttpServletRequest request) {
		return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	private ResponseEntity<RegisterResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
		FieldError error = e.getBindingResult().getFieldError();
		if (error != null) {
			return new  ResponseEntity<>(new RegisterResponse(error.getDefaultMessage(), error.getField() + "Input"), HttpStatus.BAD_REQUEST);
		}

		return new ResponseEntity<>(new RegisterResponse("Validation error!", null), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(InsufficientStockException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	private ResponseEntity<String> handleInsufficientStockException(InsufficientStockException e, HttpServletRequest request) {
		return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(UsernameAlreadyRegisteredException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	private ResponseEntity<ErrorResponse> handleUsernameAlreadyRegisteredException(UsernameAlreadyRegisteredException e, HttpServletRequest request) {
		return new ResponseEntity<>(new ErrorResponse(e.getMessage(), "username"), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(EmailAlreadyRegisteredException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	private ResponseEntity<ErrorResponse> handleEmailAlreadyRegisteredException(EmailAlreadyRegisteredException e, HttpServletRequest request) {
		return new ResponseEntity<>(new ErrorResponse(e.getMessage(), "email"), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(InvalidParameterException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	private ResponseEntity<String> handleInvalidParameterException(InvalidParameterException e, HttpServletRequest request) {
		return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(OrderNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	private ResponseEntity<String> handleOrderNotFoundException(OrderNotFoundException e, HttpServletRequest request) {
		return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(CookieNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	private ResponseEntity<String> handleCookieNotFoundException(CookieNotFoundException e, HttpServletRequest request) {
		return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(AddressNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	private ResponseEntity<String> handleAddressNotFoundException(AddressNotFoundException e, HttpServletRequest request) {
		return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(ReviewNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	private ResponseEntity<String> handleReviewNotFoundException(ReviewNotFoundException e, HttpServletRequest request) {
		return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(ForbiddenReviewEditRequestException.class)
	@ResponseStatus(HttpStatus.FORBIDDEN)
	private ResponseEntity<String> handleForbiddenReviewEditRequestException(ForbiddenReviewEditRequestException e, HttpServletRequest request) {
		return new ResponseEntity<>(e.getMessage(), HttpStatus.FORBIDDEN);
	}
}
