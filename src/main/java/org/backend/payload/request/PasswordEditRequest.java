package org.backend.payload.request;

import lombok.Getter;

@Getter
public class PasswordEditRequest {
	private long userId;

	private String oldPassword;

	private String newPassword;
}
