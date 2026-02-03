package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.model.*;
import org.backend.payload.response.CheckoutResponse;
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
	private final OrderRepository orderRepository;
	private final UserService userService;
	private final ProductService productService;
	private final AddressService addressService;
	private final DiscountService discountService;
	private final MockPaymentService  mockPaymentService;
	private final CartService cartService;

	@Override
	@Transactional
	public CheckoutResponse handleOrder(Long userId, long addressId, List<OrderedItemRequest> items) {
		Order order = new Order();
		order.setUser(userService.getUser(userId));
		order.setAddress(addressService.getAddressById(addressId).orElseThrow());
		order.setCreatedAt(LocalDateTime.now());

		BigDecimal totalPrice = BigDecimal.ZERO;

		for (OrderedItemRequest item : items) {
			Product product = productService.getProductById(item.productId());

			if (product.getStock() < item.quantity()) {
				throw new RuntimeException("Not enough stock for product: " + product.getName());
			}

			productService.updateStock(item.productId(), -item.quantity());

			Discount discount = discountService.getDiscount(product.getId(), product.getCategory().getId());
			BigDecimal currentPrice = product.getPrice();
			if (discount != null) {
				BigDecimal multiplier = BigDecimal.ONE.subtract(
					BigDecimal.valueOf(discount.getValue()).divide(BigDecimal.valueOf(100))
				);
				currentPrice = currentPrice.multiply(multiplier);
			}

			OrderedItem orderedItem = new OrderedItem(order, product, item.quantity(), currentPrice);
			order.getOrderedItems().add(orderedItem);

			totalPrice = totalPrice.add(currentPrice.multiply(BigDecimal.valueOf(item.quantity())));
		}

		order.setTotalPrice(totalPrice);

		Order savedOrder = orderRepository.save(order);

		return new CheckoutResponse(OrderToOrderResponse(savedOrder), cartService.clearCart(userId));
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
