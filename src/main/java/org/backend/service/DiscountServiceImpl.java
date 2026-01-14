package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.model.Discount;
import org.backend.model.EAppliesTo;
import org.backend.payload.request.DiscountRequest;
import org.backend.payload.response.ProductDto;
import org.backend.repository.DiscountRepository;
import org.backend.service.dto.ProductDiscountContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DiscountServiceImpl implements DiscountService {

	private final DiscountRepository discountRepository;

	@Override
	public Page<Discount> getActiveDiscounts(Pageable pageable) {
		return discountRepository.findAll(pageable);
	}

	@Override
	public Discount newDiscount(DiscountRequest discountRequest) {
		Discount discount = new Discount();
		discount.setValue(discountRequest.getValue());
		discount.setAppliesTo(discountRequest.getAppliesTo());
		discount.setTarget(discountRequest.getTarget());
		discount.setStartTime(discountRequest.getStartTime());
		discount.setEndTime(discountRequest.getEndTime());
		discount.setActive(discountRequest.isActive());

		return discountRepository.save(discount);
	}

	@Override
	public Discount getDiscount(ProductDto product) {
		return discountRepository.getDiscounts(product.getId(), product.getCategory().getId()).stream().findFirst().orElse(null);
	}

	@Override
	public Map<Long, Discount> getDiscountsForProducts(List<ProductDiscountContext> products) {
		Set<Long> productIds = products.stream().map(ProductDiscountContext::getProductId).collect(Collectors.toSet());
		Set<Long> categoryIds = products.stream().map(ProductDiscountContext::getCategoryId).collect(Collectors.toSet());

		List<Discount> discounts = discountRepository.getDiscountsForProducts(productIds, categoryIds);

		Map<Long, Discount> productDiscounts = new HashMap<>();
		Map<Long, Discount> categoryDiscounts = new HashMap<>();

		for (Discount d : discounts) {
			if (d.getAppliesTo() == EAppliesTo.PRODUCT) {
				productDiscounts.merge(d.getTarget(), d, this::max);
			} else if (d.getAppliesTo() == EAppliesTo.CATEGORY) {
				categoryDiscounts.merge(d.getTarget(), d, this::max);
			}
		}

		Map<Long, Discount> result = new HashMap<>();
		for (ProductDiscountContext product  : products) {
			Discount productDiscount = productDiscounts.get(product.getProductId());
			Discount categoryDiscount =  categoryDiscounts.get(product.getCategoryId());

			result.put(product.getProductId(), max(productDiscount, categoryDiscount));
		}

		return result;
	}

	@Override
	public Discount disableDiscount(long discountId) {
		Discount discount = discountRepository.findById(discountId).orElseThrow();
		discount.setActive(false);
		return discountRepository.save(discount);
	}

	@Override
	@Scheduled(fixedDelay = 60000)
	public void validateDiscounts() {
		List<Discount> discounts = discountRepository.findAll();

		discounts.forEach(discount -> {
			if (discount.isActive() && LocalDateTime.now().isAfter(discount.getEndTime())) {
				discount.setActive(false);
				discountRepository.save(discount);
			} else if (!discount.isActive() && LocalDateTime.now().isAfter(discount.getStartTime()) && LocalDateTime.now().isBefore(discount.getEndTime())) {
				discount.setActive(true);
				discountRepository.save(discount);
			}
		});
	}

	private Discount max(Discount a, Discount b) {
		if (a == null) return b;
		if (b == null) return a;
		return a.getValue() >= b.getValue() ? a : b;
	}
}
