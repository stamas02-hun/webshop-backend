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

	@OneToOne
	private Order order;

	@Enumerated(EnumType.STRING)
	private EPaymentStatus status = EPaymentStatus.PENDING;

	private String transactionId;

	private BigDecimal amount;

	private LocalDateTime createdAt = LocalDateTime.now();

	public Payment(Order order) {
		this.order = order;
	}
}
