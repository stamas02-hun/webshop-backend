package org.backend.payload.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class UserAddressRequest {
	@NotNull(message = "Missing user ID")
	private long userId;

	@NotNull(message = "Missing address county")
	@NotEmpty(message = "Missing address county")
	private String county;

	@NotNull(message = "Missing address postal code")
	@NotEmpty(message = "Missing address postal code")
	private String postalCode;

	@NotNull(message = "Missing address city")
	@NotEmpty(message = "Missing address city")
	private String city;

	@NotNull(message = "Missing address street")
	@NotEmpty(message = "Missing address street")
	private String street;

	@NotNull(message = "Missing address house number")
	@NotEmpty(message = "Missing address house number")
	private String houseNumber;

	private String additionalInfo;
}
