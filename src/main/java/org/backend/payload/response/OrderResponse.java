package org.backend.payload.response;

import org.backend.model.EOrderState;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderResponse(
		long orderId,
		BigDecimal totalPrice,
		EOrderState state,
		List<OrderedItemResponse> items,
		OffsetDateTime createdAt,
		OffsetDateTime paidAt,
		OffsetDateTime completedAt,
		String customerEmail,
		String customerName,
		String customerPhoneNumber,
		String addressPostalCode,
		String addressCounty,
		String addressCity,
		String addressStreet,
		String addressHouseNumber,
		String additionalInfo
	) implements Serializable { }
