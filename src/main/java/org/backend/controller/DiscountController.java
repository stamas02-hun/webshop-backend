package org.backend.controller;

import lombok.RequiredArgsConstructor;
import org.backend.payload.request.DiscountRequest;
import org.backend.payload.response.DiscountResponse;
import org.backend.service.DiscountService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/discount")
@RequiredArgsConstructor
public class DiscountController {

	private final DiscountService discountService;

	@GetMapping("/active")
	public ResponseEntity<List<DiscountResponse>> getAllDiscounts() {
		List<DiscountResponse> discounts = discountService.getActiveDiscounts();
		return ResponseEntity.ok(discounts);
	}

	@GetMapping("/future")
	@PreAuthorize("hasRole('ROLE_WORKER')")
	public ResponseEntity<Page<DiscountResponse>> getFutureDiscounts(@RequestParam int page,  @RequestParam int size) {
		return ResponseEntity.ok(discountService.getFutureDiscounts(PageRequest.of(page, size)));
	}

	@GetMapping
	@PreAuthorize("hasRole('ROLE_WORKER')")
	public ResponseEntity<List<DiscountResponse>> getRelevantDiscounts() {
		return ResponseEntity.ok(discountService.getRelevantDiscounts());
	}

	@GetMapping("/number-of-active")
	public ResponseEntity<Integer> getNumberOfActiveDiscounts() {
		return ResponseEntity.ok(discountService.getNumberOfActiveDiscounts());
	}

	@PostMapping("/new")
	@PreAuthorize("hasRole('ROLE_WORKER')")
	public ResponseEntity<DiscountResponse> createDiscount(@RequestBody DiscountRequest discountRequest) {
		DiscountResponse discount = discountService.newDiscount(discountRequest);
		return ResponseEntity.ok(discount);
	}

	@PostMapping("/disable")
	@PreAuthorize("hasRole('ROLE_WORKER')")
	public ResponseEntity<?> disableDiscount(@RequestParam long discountId) {
		discountService.disableDiscount(discountId);
		return ResponseEntity.ok().build();
	}
}
