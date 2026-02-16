package org.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "discounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Discount {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	@NotNull
	private double value;

	@Enumerated(EnumType.STRING)
	@Column(name = "applies_to", columnDefinition = "discount_cat")
	private EAppliesTo appliesTo;

	@NotNull
	private long target;

	@NotNull
	private OffsetDateTime startTime;

	@NotNull
	private OffsetDateTime endTime;

	@NotNull
	private boolean active;

	@NotNull
	private boolean disabled = false;
}
