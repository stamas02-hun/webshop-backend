package org.backend.controller;

import lombok.RequiredArgsConstructor;
import org.backend.model.EOrderState;
import org.backend.payload.request.OrderRequest;
import org.backend.payload.response.CheckoutResponse;
import org.backend.payload.response.OrderResponse;
import org.backend.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

	private final OrderService orderService;

	@PostMapping("/new")
	public ResponseEntity<CheckoutResponse> postNewOrder(@RequestBody OrderRequest orderRequest) {
		return new ResponseEntity<>(orderService.handleOrder(orderRequest.userId(), orderRequest.addressId(), orderRequest.orderedItems()), HttpStatus.CREATED);
	}

	@PostMapping("/{id}/pay")
	public ResponseEntity<OrderResponse> payment(@PathVariable("id") long orderId) {
		OrderResponse orderResponse = orderService.handlePayment(orderId);
		return new ResponseEntity<>(orderResponse, orderResponse.state().equals(EOrderState.PAID) ? HttpStatus.OK : HttpStatus.PAYMENT_REQUIRED);
	}

	@GetMapping("/my-orders")
	public ResponseEntity<List<OrderResponse>> getMyOrders(@RequestParam(required = true, name = "u") long userId) {
		List<OrderResponse> orders = orderService.getOrdersForUser(userId);
		return ResponseEntity.ok(orders);
	}

	//@GetMapping("/view-order")

	@GetMapping("/view-orders")
	@PreAuthorize("hasRole('ROLE_WORKER')")
	public ResponseEntity<List<OrderResponse>> manageOrders(@RequestParam(value = "s") EOrderState state) {
		return ResponseEntity.ok(orderService.getOrdersByState(state));
	}

	@PutMapping("/post")
	@PreAuthorize("hasRole('ROLE_WORKER')")
	public ResponseEntity<OrderResponse> putOrder(@RequestParam("id") long orderId) {
		return ResponseEntity.ok().body(null);
	}
}
