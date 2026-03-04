package org.backend.payload.request;

import lombok.Getter;

@Getter
public class UserAddressRequest {
	private long userId;

	private String county;

	private String postalCode;

	private String city;

	private String street;

	private String houseNumber;

	private String additionalInfo;
}
