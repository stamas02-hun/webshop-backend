package org.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	@NotNull
	private OffsetDateTime createdAt = OffsetDateTime.now(ZoneId.of("Europe/Budapest"));

	private OffsetDateTime paidAt = null;

	private OffsetDateTime completedAt = null;

	@NotNull
	@Enumerated(EnumType.STRING)
	private EOrderState state = EOrderState.AWAITING_PAYMENT;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "address_id", nullable = false)
	private Address address;

	@OneToMany(
			mappedBy = "order",
			cascade = CascadeType.ALL,
			orphanRemoval = true
	)
	private List<OrderedItem> orderedItems = new ArrayList<>();

	private BigDecimal totalPrice;
}
