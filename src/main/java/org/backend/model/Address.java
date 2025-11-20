package org.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "addresses")
public class Address {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	@NotBlank
	private String county;

	@NotNull
	private int postalCode;

	@NotBlank
	private String city;

	@NotBlank
	private String street;

	@NotNull
	private int houseNumber;

	private String additionalInfo;
}