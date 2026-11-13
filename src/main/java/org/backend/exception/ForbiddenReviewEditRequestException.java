package org.backend.exception;

public class ForbiddenReviewEditRequestException extends RuntimeException {
    public ForbiddenReviewEditRequestException(String message) {
        super(message);
    }
}
