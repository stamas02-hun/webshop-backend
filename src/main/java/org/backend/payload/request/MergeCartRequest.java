package org.backend.payload.request;

import org.backend.payload.response.CartItemDto;

public record MergeCartRequest(
		CartItemDto[] items
) { }
