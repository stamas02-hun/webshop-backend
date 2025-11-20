package org.backend.service;

import org.backend.model.Discount;
import org.backend.payload.request.DiscountRequest;
import org.backend.payload.response.ProductDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DiscountService {
	Page<Discount> getActiveDiscounts(Pageable pageable);

	Discount newDiscount(DiscountRequest discount);

	Discount disableDiscount(long discountId);

	Discount getDiscount(ProductDto product);

	void validateDiscounts();
}
