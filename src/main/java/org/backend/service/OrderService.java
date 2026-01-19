package org.backend.service;

import org.backend.model.EOrderState;
import org.backend.model.Order;
import org.backend.service.dto.OrderedItemRequest;

import java.util.List;
import java.util.Optional;

public interface OrderService {
	Order handleOrder(Long userId, long addressId, List<OrderedItemRequest> items);

	Optional<Order> findById(Long id);

	List<Order> getOrdersForUser(long userId);

	void finalizePayment(long orderId);

	void handlePaymentFailure(long orderId);

	List<Order> getOrdersByState(EOrderState state);

	Optional<Order> getOrderWithItems(Long orderId);
}
