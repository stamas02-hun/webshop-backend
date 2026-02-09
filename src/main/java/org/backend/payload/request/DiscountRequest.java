package org.backend.payload.request;

import lombok.Getter;
import lombok.Setter;
import org.backend.model.EAppliesTo;

import java.time.OffsetDateTime;

@Getter
@Setter
public class DiscountRequest {
	private double value;

	private EAppliesTo appliesTo;

	private long target;

	private OffsetDateTime startTime;

	private OffsetDateTime endTime;

	private boolean active;
}
