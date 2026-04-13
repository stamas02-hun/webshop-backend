package org.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.backend.payload.request.UserAddressRequest;

@Entity
@Table(name = "addresses")
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class Address {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	@NotBlank
	private String county;

	@NotNull
	private String postalCode;

	@NotBlank
	private String city;

	@NotBlank
	private String street;

	@NotNull
	private String houseNumber;

	private String additionalInfo;

	public Address(UserAddressRequest addressRequest) {
		this.county = addressRequest.getCounty();
		this.postalCode = addressRequest.getPostalCode();
		this.city = addressRequest.getCity();
		this.street = addressRequest.getStreet();
		this.houseNumber = addressRequest.getHouseNumber();
		this.additionalInfo = addressRequest.getAdditionalInfo() != null ? addressRequest.getAdditionalInfo() : null;
	}
}