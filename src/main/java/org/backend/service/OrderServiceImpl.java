package org.backend.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.backend.model.EOrderState;
import org.backend.model.Order;
import org.backend.model.OrderedItem;
import org.backend.model.Product;
import org.backend.repository.OrderRepository;
import org.backend.service.dto.OrderedItemRequest;
import org.springframework.stereotype.Service;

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

	@Override
	@Transactional
	public Order createOrder(Long userId, long addressId, List<OrderedItemRequest> items) {
		Order order = new Order();
		order.setUserId(userId);
		order.setAddressId(addressId);
		order.setState(EOrderState.AWAITING_PAYMENT);
		order.setCreatedAt(LocalDateTime.now());
		BigDecimal totalPrice = new BigDecimal(0);

		for (OrderedItemRequest item : items) {
			Product product = productService.getProductById(item.productId());
			if (product.getStock() < item.quantity()) {
				throw new RuntimeException("Not enough stock for product: " + product.getName());
			}

			product.setStock(product.getStock() - item.quantity());
			productService.updateStock(item.productId(), -item.quantity());
			OrderedItem orderedItem = new OrderedItem(order, product, item.quantity(), product.getPrice());
			order.getOrderedItems().add(orderedItem);
			totalPrice = totalPrice.add(orderedItem.getCurrentPrice().multiply(BigDecimal.valueOf(item.quantity())));
		}

		order.setTotalPrice(totalPrice);

		return orderRepository.save(order);

		/* fizetés, ellenőrzés */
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
	public void finalizePayment(long orderId) {

	}

	@Override
	public void handlePaymentFailure(long orderId) {

	}

	@Override
	public List<Order> getOrdersByState(EOrderState state) {
		return orderRepository.findAllByStateOrderByCreatedAtDesc(state);
	}

	@Override
	public Optional<Order> getOrderWithItems(Long orderId) {
		return orderRepository.findByIdWithItems(orderId);
	}
}
