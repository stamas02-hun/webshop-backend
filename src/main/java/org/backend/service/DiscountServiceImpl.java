package org.backend.service;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.backend.model.Discount;
import org.backend.model.EAppliesTo;
import org.backend.model.Product;
import org.backend.model.SubCategory;
import org.backend.payload.request.DiscountRequest;
import org.backend.payload.response.DiscountResponse;
import org.backend.payload.response.ProductDto;
import org.backend.repository.DiscountRepository;
import org.backend.repository.ProductRepository;
import org.backend.service.dto.ProductDiscountContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DiscountServiceImpl implements DiscountService {

	private final SubCategoryService subCategoryService;
	private final ProductRepository productRepository;
	private final DiscountRepository discountRepository;

	@Getter
	private List<Discount> recentlyValidatedDiscounts = new ArrayList<>();

	@Override
	public Page<DiscountResponse> getActiveDiscounts(Pageable pageable) {
		return discountRepository.findActiveDiscounts(OffsetDateTime.now(ZoneId.of("Europe/Budapest")), pageable);
	}

	@Override
	public Page<DiscountResponse> getFutureDiscounts(Pageable pageable) {
		return discountRepository.findFutureDiscounts(OffsetDateTime.now(ZoneId.of("Europe/Budapest")), pageable);
	}

	@Override
	public List<DiscountResponse> getRelevantDiscounts() {
		return discountRepository.findRelevantDiscounts(OffsetDateTime.now());
	}

	@Override
	public DiscountResponse newDiscount(DiscountRequest discountRequest) {
		Discount discount = new Discount();
		discount.setValue(discountRequest.getValue());
		discount.setAppliesTo(discountRequest.getAppliesTo());
		discount.setTarget(discountRequest.getTarget());
		discount.setStartTime(discountRequest.getStartTime());
		discount.setEndTime(discountRequest.getEndTime());
		discount.setActive(discountRequest.isActive());

		discount = discountRepository.save(discount);

		return getDiscountResponse(discount);
	}

	@Override
	public Discount getDiscount(long productId, long subCategoryId) {
		return discountRepository.getDiscounts(productId, subCategoryId).stream().findFirst().orElse(null);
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
	public void disableDiscount(long discountId) {
		Discount discount = discountRepository.findById(discountId).orElseThrow();
		discount.setActive(false);
		discount.setDisabled(true);
		discountRepository.save(discount);
	}

	@Override
	@Scheduled(fixedDelay = 60000)
	public void validateDiscounts() {
		List<Discount> discounts = discountRepository.findAllDiscountsToBeValidated(OffsetDateTime.now(ZoneId.of("Europe/Budapest")));

		discounts.forEach(discount -> {
			discount.setActive(!discount.isActive());
		});

		recentlyValidatedDiscounts = discounts;
		discountRepository.saveAll(discounts);
	}

	@Override
	public int getNumberOfActiveDiscounts() {
		return discountRepository.countAllByActiveTrue();
	}

	private Discount max(Discount a, Discount b) {
		if (a == null) return b;
		if (b == null) return a;
		return a.getValue() >= b.getValue() ? a : b;
	}

	private DiscountResponse getDiscountResponse(Discount discount) {
		String targetName = "";

		if (discount.getAppliesTo() == EAppliesTo.PRODUCT) {
			targetName = productRepository.getFullProductName(discount.getTarget());
		} else {
			SubCategory subCategory = subCategoryService.getSubCategoryById(discount.getTarget());
			targetName = subCategory.getName();
		}

		return new DiscountResponse(discount.getId(), discount.getValue(), discount.getAppliesTo(), discount.getStartTime(), discount.getEndTime(), discount.getTarget(), targetName);
	}
}
