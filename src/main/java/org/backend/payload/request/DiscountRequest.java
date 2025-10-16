package org.backend.payload.request;

import lombok.Getter;
import lombok.Setter;
import org.backend.model.EAppliesTo;

import java.time.LocalDateTime;

@Getter
@Setter
public class DiscountRequest {
	private double value;

	private EAppliesTo appliesTo;

	private long target;

	private LocalDateTime startTime;

	private LocalDateTime endTime;

	private boolean active;
}
