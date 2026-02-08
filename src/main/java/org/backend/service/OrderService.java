package org.backend.service;

import org.backend.model.EOrderState;
import org.backend.model.Order;
import org.backend.payload.request.OrderedItemRequest;
import org.backend.payload.response.CheckoutResponse;
import org.backend.payload.response.OrderResponse;

import java.util.List;
import java.util.Optional;

public interface OrderService {
	CheckoutResponse handleOrder(Long userId, long addressId, List<OrderedItemRequest> items);

	OrderResponse handlePayment(long orderId);

	Optional<OrderResponse> findById(Long id);

	List<OrderResponse> getOrdersForUser(long userId);

	List<OrderResponse> getOrdersByState(EOrderState state);

	Optional<Order> getOrderWithItems(Long orderId);

	List<OrderResponse> postOrder(long orderId);

	void handleExpiredOrders();
}
