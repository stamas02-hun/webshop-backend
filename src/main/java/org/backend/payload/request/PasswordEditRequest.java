package org.backend.payload.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PasswordEditRequest {
	@NotNull(message = "Missing user ID")
	private Long userId;

	@NotNull(message = "Missing old password")
	@NotEmpty(message = "Missing old password")
	private String oldPassword;

	@NotNull(message = "Missing new password")
	@NotEmpty(message = "Missing new password")
	private String newPassword;
}
