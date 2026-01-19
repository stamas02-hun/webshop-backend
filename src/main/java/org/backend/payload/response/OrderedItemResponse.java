package org.backend.payload.response;

import java.math.BigDecimal;

public record OrderedItemResponse(long productId, short quantity, BigDecimal price) { }
