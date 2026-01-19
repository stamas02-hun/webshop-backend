package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.model.*;
import org.backend.payload.response.OrderResponse;
import org.backend.payload.response.OrderedItemResponse;
import org.backend.repository.OrderRepository;
import org.backend.payload.request.OrderedItemRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

	private OrderRepository orderRepository;
	private UserService userService;
	private ProductService productService;
	private AddressService addressService;
	private MockPaymentService  mockPaymentService;

	@Override
	@Transactional
	public OrderResponse handleOrder(Long userId, long addressId, List<OrderedItemRequest> items) {
		Order order = new Order();
		order.setUser(userService.getUser(userId));
		order.setAddress(addressService.getAddressById(addressId).orElseThrow());
		order.setState(EOrderState.AWAITING_PAYMENT);
		order.setCreatedAt(LocalDateTime.now());
		BigDecimal totalPrice = new BigDecimal(0);

		for (OrderedItemRequest item : items) {
			Product product = productService.getProductById(item.productId());
			if (product.getStock() < item.quantity()) {
				throw new RuntimeException("Not enough stock for product: " + product.getName());
			}

			productService.updateStock(item.productId(), -item.quantity());
			OrderedItem orderedItem = new OrderedItem(order, product, item.quantity(), product.getPrice());
			order.getOrderedItems().add(orderedItem);
			totalPrice = totalPrice.add(orderedItem.getCurrentPrice().multiply(BigDecimal.valueOf(item.quantity())));
		}

		order.setTotalPrice(totalPrice);

		return OrderToOrderResponse(orderRepository.save(order));
	}

	@Override
	@Transactional
	public OrderResponse handlePayment(long orderId) {
		Order order = orderRepository.findById(orderId).orElseThrow();
		Payment payment = mockPaymentService.processPayment(order);

		if (payment.getStatus().equals(EPaymentStatus.SUCCESSFUL)) {
			order.setState(EOrderState.PAID);
		}
		else {
			order.setState(EOrderState.CANCELLED);

			for (OrderedItem item : order.getOrderedItems()) {
				productService.updateStock(item.getProduct().getId(), item.getQuantity());
			}
		}

		return OrderToOrderResponse(orderRepository.save(order));
	}

	@Override
	public Optional<OrderResponse> findById(Long id) {
		Optional<Order> order = orderRepository.findById(id);
		return order.map(this::OrderToOrderResponse);
	}

	@Override
	public List<OrderResponse> getOrdersForUser(long userId) {
		return orderRepository.findAllByUserIdOrderByCreatedAtDesc(userId).stream().map(this::OrderToOrderResponse).toList();
	}

	@Override
	public List<OrderResponse> getOrdersByState(EOrderState state) {
		return orderRepository.findAllByStateOrderByCreatedAtDesc(state).stream().map(this::OrderToOrderResponse).toList();
	}

	@Override
	public Optional<Order> getOrderWithItems(Long orderId) {
		return orderRepository.findByIdWithItems(orderId);
	}

	private OrderResponse OrderToOrderResponse(Order order) {
		List<OrderedItemResponse> items = order.getOrderedItems().stream().map(i -> new OrderedItemResponse(i.getProduct().getId(), i.getQuantity(), i.getCurrentPrice().multiply(BigDecimal.valueOf(i.getQuantity())))).toList();
		return new OrderResponse(order.getId(), order.getTotalPrice(), order.getState(), items);
	}
}
