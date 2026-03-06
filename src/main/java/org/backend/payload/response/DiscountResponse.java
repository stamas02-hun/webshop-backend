package org.backend.payload.response;

import org.backend.model.EAppliesTo;

import java.io.Serializable;
import java.time.OffsetDateTime;

public record DiscountResponse(
		long id,
		double value,
		EAppliesTo appliesTo,
		OffsetDateTime startTime,
		OffsetDateTime endTime,
		long targetId,
		String targetName
) implements Serializable { }
