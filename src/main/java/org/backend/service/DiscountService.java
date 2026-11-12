package org.backend.service;

import org.backend.model.Discount;
import org.backend.payload.request.DiscountRequest;
import org.backend.payload.response.DiscountResponse;
import org.backend.service.dto.ProductDiscountContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface DiscountService {
	Page<DiscountResponse> getActiveDiscounts(Pageable pageable);

	Page<DiscountResponse> getFutureDiscounts(Pageable pageable);

	List<DiscountResponse> getRelevantDiscounts();

	DiscountResponse newDiscount(DiscountRequest discount);

	void disableDiscount(long discountId);

	Discount getDiscount(long productId, long subCategoryId);

	Map<Long, Discount> getDiscountsForProducts(List<ProductDiscountContext> products);

	void validateDiscounts();

	int getNumberOfActiveDiscounts();
}
