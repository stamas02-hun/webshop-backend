package org.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
public class Order {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	private long userId;

	@NotNull
	private LocalDateTime createdAt = LocalDateTime.now();

	private LocalDateTime completedAt = null;

	@NotNull
	@Enumerated(EnumType.STRING)
	private EOrderState state = EOrderState.AWAITING_PAYMENT;

	@NotNull
	private long addressId;

	@OneToMany(
			mappedBy = "order",
			cascade = CascadeType.ALL,
			orphanRemoval = true
	)
	private List<OrderedItem> orderedItems = new ArrayList<>();

	private BigDecimal totalPrice;
}
