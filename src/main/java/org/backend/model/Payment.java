package org.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
public class Payment {
	@Id
	private UUID id = UUID.randomUUID();

	@OneToOne
	private Order order;

	@Enumerated(EnumType.STRING)
	private EPaymentStatus status =  EPaymentStatus.PENDING;

	private String transactionId;

	private LocalDateTime createdAt =  LocalDateTime.now();
}
