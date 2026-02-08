package org.backend.payload.response;

import java.io.Serializable;

public record RegisterResponse(String message, String field) implements Serializable { }
