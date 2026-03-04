package org.backend.payload.request;

import java.util.List;

public record OrderRequest(
		List<OrderedItemRequest> orderedItems,
		Long userId,
		String customerEmail,
		String customerName,
		String customerPhoneNumber,
		String addressPostalCode,
		String addressCounty,
		String addressCity,
		String addressStreet,
		String addressHouseNumber,
		String additionalInfo
) { }
