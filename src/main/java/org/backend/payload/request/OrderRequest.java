package org.backend.payload.request;

import java.util.List;

public record OrderRequest(List<OrderedItemRequest> orderedItems, long userId, long addressId) { }
