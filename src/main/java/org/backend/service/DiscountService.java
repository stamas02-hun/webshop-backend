package org.backend.service;

import org.backend.model.Discount;
import org.backend.payload.request.DiscountRequest;
import org.backend.payload.response.ProductDto;
import org.backend.service.dto.ProductDiscountContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface DiscountService {
	Page<Discount> getActiveDiscounts(Pageable pageable);

	Discount newDiscount(DiscountRequest discount);

	Discount disableDiscount(long discountId);

	Discount getDiscount(long productId, long subCategoryId);

	Map<Long, Discount> getDiscountsForProducts(List<ProductDiscountContext> products);

	void validateDiscounts();
}
