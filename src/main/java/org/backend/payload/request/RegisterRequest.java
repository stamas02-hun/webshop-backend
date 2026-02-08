package org.backend.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

@Getter
@Setter
@AllArgsConstructor
public class RegisterRequest {
	@NotBlank(message = "Missing username!")
	@Length(min = 5, max = 30, message = "The length of the username must be between 5 and 30 characters!")
	private String username;

	@NotBlank(message = "Missing password!")
	private String password;

	@NotBlank(message = "Missing e-mail address!")
	@Length(min = 5, max = 50, message = "The length of the e-mail address must be between 5 and 50 characters!")
	@Pattern(regexp = "[a-zA-Z0-9.]{3,}@[a-zA-Z]{3,}.[a-zA-Z]{2,}", message = "Invalid e-mail address!")
	private String email;
}
