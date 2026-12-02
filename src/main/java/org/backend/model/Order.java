package org.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = true, cascade = CascadeType.DETACH)
	@JoinColumn(name = "user_id", nullable = true)
	private User user;

	@NotNull(message = "Missing customer name!")
	private String customerName;

	@NotNull(message = "Missing e-mail address!")
	@Email(message = "Invalid e-mail address!")
	private String customerEmail;

	@NotNull(message = "Missing phone number!")
	//@Pattern(regexp = "^\\+?[0-9]{8,20}$", message = "Invalid phone number!")
	private String customerPhoneNumber;

	@CreationTimestamp
	private OffsetDateTime createdAt;// = OffsetDateTime.now(ZoneId.of("Europe/Budapest"));

	private OffsetDateTime paidAt = null;

	private OffsetDateTime completedAt = null;

	@NotNull
	@Enumerated(EnumType.STRING)
	private EOrderState state = EOrderState.AWAITING_PAYMENT;

	@NotNull(message = "Missing postal code for delivery address!")
	private String addressPostalCode;

	@NotNull(message = "Missing county for delivery address!")
	private String addressCounty;

	@NotNull(message = "Missing city for delivery address!")
	private String addressCity;

	@NotNull(message = "Missing street for delivery address!")
	private String addressStreet;

	@NotNull(message = "Missing house number for delivery address!")
	private String addressHouseNumber;

	@NotNull(message = "Missing additional info for delivery address!") // kinda unnecessary as additionalInfo's default value is an empty string on the front-end -> will never be null?
	private String additionalInfo = "";

	@OneToMany(
			mappedBy = "order",
			cascade = CascadeType.ALL,
			orphanRemoval = true
	)
	private List<OrderedItem> orderedItems = new ArrayList<>();

	@NotNull
	private BigDecimal totalPrice;
}
