package org.backend.service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class ProductDiscountContext {
	private final Long productId;
	private final Long categoryId;
}
