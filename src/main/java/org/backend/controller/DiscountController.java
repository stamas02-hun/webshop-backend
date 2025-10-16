package org.backend.controller;

import lombok.RequiredArgsConstructor;
import org.backend.model.Discount;
import org.backend.payload.request.DiscountRequest;
import org.backend.service.DiscountService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/discount")
@RequiredArgsConstructor
public class DiscountController {

	private final DiscountService discountService;

	@GetMapping("/active")
	@PreAuthorize("hasRole('ROLE_WORKER')")
	public ResponseEntity<Page<Discount>> getAllDiscounts(Pageable pageable) {
		Page<Discount> discounts = discountService.getActiveDiscounts(pageable);
		return ResponseEntity.ok(discounts);
	}

	@PostMapping("/new")
	@PreAuthorize("hasRole('ROLE_WORKER')")
	public ResponseEntity<Discount> createDiscount(@RequestBody DiscountRequest discountRequest) {
		Discount discount = discountService.newDiscount(discountRequest);
		return ResponseEntity.ok(discount);
	}

	@PostMapping("/disable")
	@PreAuthorize("hasRole('ROLE_WORKER')")
	public ResponseEntity<Discount> disableDiscount(@RequestParam long discountId) {
		Discount discount = discountService.disableDiscount(discountId);
		return ResponseEntity.ok(discount);
	}
}
