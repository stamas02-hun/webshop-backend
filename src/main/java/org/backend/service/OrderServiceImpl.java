package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.model.*;
import org.backend.repository.OrderRepository;
import org.backend.service.dto.OrderedItemRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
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
	public Order handleOrder(Long userId, long addressId, List<OrderedItemRequest> items) {
		Order order = createOrder(userId, addressId, items);

		Payment payment = mockPaymentService.processPayment(order);

		if (payment.getStatus().equals(EPaymentStatus.SUCCESSFUL)) {
			finalizePayment(order.getId());
		}
		else {
			handlePaymentFailure(order.getId());
		}

		return order;
	}

	@Override
	public Optional<Order> findById(Long id) {
		return orderRepository.findById(id);
	}

	@Override
	public List<Order> getOrdersForUser(long userId) {
		return orderRepository.findAllByUserIdOrderByCreatedAtDesc(userId);
	}

	@Override
	@Transactional(propagation =  Propagation.REQUIRES_NEW)
	public void finalizePayment(long orderId) {
		Order order = orderRepository.findById(orderId).orElseThrow();
		order.setState(EOrderState.PAID);
		orderRepository.save(order);
	}

	@Override
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void handlePaymentFailure(long orderId) {
		Order order = orderRepository.findById(orderId).orElseThrow();
		order.setState(EOrderState.CANCELLED);

		for (OrderedItem item : order.getOrderedItems()) {
			productService.updateStock(item.getProduct().getId(), item.getQuantity());
		}
		orderRepository.save(order);
	}

	@Override
	public List<Order> getOrdersByState(EOrderState state) {
		return orderRepository.findAllByStateOrderByCreatedAtDesc(state);
	}

	@Override
	public Optional<Order> getOrderWithItems(Long orderId) {
		return orderRepository.findByIdWithItems(orderId);
	}

	@Transactional
	protected Order createOrder(Long userId, long addressId, List<OrderedItemRequest> items) {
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

		return orderRepository.save(order);
	}
}
