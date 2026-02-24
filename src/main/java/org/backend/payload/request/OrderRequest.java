package org.backend.payload.request;

import java.util.List;

public record OrderRequest(List<OrderedItemRequest> orderedItems, long userId, int addressPostalCode, String addressCounty, String addressCity, String addressStreet, int addressHouseNumber, String additionalInfo) { }
