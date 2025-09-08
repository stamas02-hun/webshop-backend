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
	@NotBlank
	@Length(min = 4, max = 20)
	private String username;

	@NotBlank
	private String password;

	@NotBlank
	@Length(min = 5, max = 50)
	@Pattern(regexp = "[a-zA-Z0-9.]{3,}@[a-zA-Z]{3,}.[a-zA-Z]{2,}")
	private String email;
}
