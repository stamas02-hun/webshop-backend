package org.backend.controller;

import lombok.RequiredArgsConstructor;
import org.backend.model.EOrderState;
import org.backend.payload.request.OrderRequest;
import org.backend.payload.response.CheckoutResponse;
import org.backend.payload.response.OrderResponse;
import org.backend.service.OrderService;
import org.backend.service.UserDetailsImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

	private final OrderService orderService;

	@PostMapping("/new")
	public ResponseEntity<CheckoutResponse> createNewOrder(@RequestBody OrderRequest orderRequest, Authentication authentication) {
		Long userId = null;

		if (authentication != null) {
			UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
			userId = userDetails.getId();
		}

		return new ResponseEntity<>(orderService.handleOrder(orderRequest, userId), HttpStatus.CREATED);
	}

	@PostMapping("/{id}/pay")
	public ResponseEntity<OrderResponse> payment(@PathVariable("id") long orderId) {
		OrderResponse orderResponse = orderService.handlePayment(orderId);
		return ResponseEntity.ok(orderResponse);
	}

	@GetMapping("/my-orders")
	@PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_WORKER', 'ROLE_ADMIN')")
	public ResponseEntity<List<OrderResponse>> getMyOrders(Authentication authentication) {
		UserDetailsImpl user = (UserDetailsImpl) authentication.getPrincipal();
		List<OrderResponse> orders = orderService.getOrdersForUser(user.getId());
		return ResponseEntity.ok(orders);
	}

	@GetMapping("/users-orders")
	@PreAuthorize("hasRole('ROLE_ADMIN')")
	public ResponseEntity<List<OrderResponse>> getUserOrders(@RequestParam(required = true, name = "u") long userId) {
		List<OrderResponse> orders = orderService.getOrdersForUser(userId);
		return ResponseEntity.ok(orders);
	}

	@GetMapping("/view-orders")
	@PreAuthorize("hasRole('ROLE_WORKER')")
	public ResponseEntity<List<OrderResponse>> manageOrders(@RequestParam(value = "s") EOrderState state) {
		return ResponseEntity.ok(orderService.getOrdersByState(state));
	}

	@PutMapping("/post")
	@PreAuthorize("hasRole('ROLE_WORKER')")
	public ResponseEntity<List<OrderResponse>> postOrder(@RequestParam("id") long orderId) {
		return ResponseEntity.ok().body(orderService.postOrder(orderId));
	}
}
