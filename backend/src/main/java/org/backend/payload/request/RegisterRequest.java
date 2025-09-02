package org.backend.payload.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

@Getter
@Setter
public class RegisterRequest {
	@NotBlank
	@Length(min = 4, max = 20)
	private String username;

	private String password;

	private String email;
}
