package org.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
public class Payment {
	@Id
	private UUID id = UUID.randomUUID();

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "order_id", nullable = false)
	private Order order;

	@Enumerated(EnumType.STRING)
	private EPaymentStatus status = EPaymentStatus.PENDING;

	private String providerPaymentId;

	private BigDecimal amount;

	private String currency;

	private String failureCode;

	private String failureMessage;

	private LocalDateTime createdAt = LocalDateTime.now();

	private LocalDateTime updatedAt;

	public Payment(Order order, String currency) {
		this.order = order;
		this.amount = order.getTotalPrice();
		this.currency = currency;
	}
}
