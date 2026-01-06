package org.backend.payload.request;

import lombok.Getter;

@Getter
public class UserAddressRequest {
	private long userId;

	private String county;

	private int postalCode;

	private String city;

	private String street;

	private int houseNumber;

	private String additionalInfo;
}
