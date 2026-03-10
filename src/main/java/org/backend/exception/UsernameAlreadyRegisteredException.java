package org.backend.exception;

public class UsernameAlreadyRegisteredException extends RuntimeException {
	public UsernameAlreadyRegisteredException(String message) {
		super(message);
	}
}
