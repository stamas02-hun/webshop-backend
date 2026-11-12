package org.backend.service;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.backend.exception.InsufficientStockException;
import org.backend.exception.OrderNotFoundException;
import org.backend.model.*;
import org.backend.payload.request.OrderRequest;
import org.backend.payload.response.CheckoutResponse;
import org.backend.payload.response.OrderResponse;
import org.backend.payload.response.OrderedItemResponse;
import org.backend.repository.OrderRepository;
import org.backend.payload.request.OrderedItemRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
	private final OrderRepository orderRepository;
	private final UserService userService;
	private final ProductService productService;
	private final DiscountService discountService;
	private final MockPaymentService  mockPaymentService;
	private final CartService cartService;

	@Getter
	private List<Order> recentlyExpiredOrders = new ArrayList<>();

	@Override
	@Transactional
	public CheckoutResponse handleOrder(OrderRequest orderRequest) {
		Order order = new Order();
		order.setUser(orderRequest.getUserId() == null ? null : userService.getUser(orderRequest.getUserId()));
		order.setCustomerEmail(orderRequest.getCustomerEmail());
		order.setCustomerName(orderRequest.getCustomerName());
		order.setCustomerPhoneNumber(orderRequest.getCustomerPhoneNumber());
		order.setAddressPostalCode(orderRequest.getAddressPostalCode());
		order.setAddressCounty(orderRequest.getAddressCounty());
		order.setAddressCity(orderRequest.getAddressCity());
		order.setAddressStreet(orderRequest.getAddressStreet());
		order.setAddressHouseNumber(orderRequest.getAddressHouseNumber());
		order.setAdditionalInfo(orderRequest.getAdditionalInfo());
		ZonedDateTime.now(ZoneId.of("Europe/Budapest"));

		BigDecimal totalPrice = BigDecimal.ZERO;

		for (OrderedItemRequest item : orderRequest.getOrderedItems()) {
			Product product = productService.getProductById(item.productId());

			if (product.getStock() < item.quantity()) {
				throw new InsufficientStockException(String.format("There is insufficient stock for product: %s %s, we cannot take your order at the moment!", product.getBrand().getName(), product.getName()));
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

		return new CheckoutResponse(orderToOrderResponse(savedOrder), orderRequest.getUserId() == null ? null : cartService.clearCart(orderRequest.getUserId()));
	}

	@Override
	@Transactional
	@Deprecated
	public OrderResponse handlePayment(long orderId) {
		Order order = orderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException("Cannot find order with ID: " + orderId));
		if (order.getState() != EOrderState.AWAITING_PAYMENT) return orderToOrderResponse(order);

		Payment payment = mockPaymentService.processPayment(order);

		if (payment.getStatus().equals(EPaymentStatus.SUCCESSFUL)) {
			order.setState(EOrderState.PAID);
			order.setPaidAt(OffsetDateTime.now(ZoneId.of("Europe/Budapest")));
		}

		return orderToOrderResponse(orderRepository.save(order));
	}

	@Override
	public Optional<OrderResponse> findById(Long id) {
		Optional<Order> order = orderRepository.findById(id);
		return order.map(this::orderToOrderResponse);
	}

	@Override
	public List<OrderResponse> getOrdersForUser(long userId) {
		return orderRepository.findUserOrders(userId).stream().map(this::orderToOrderResponse).toList();
	}

	@Override
	public List<OrderResponse> getOrdersByState(EOrderState state) {
		return orderRepository.findAllByStateOrderByCreatedAtDesc(state).stream().map(this::orderToOrderResponse).toList();
	}

	@Override
	public Optional<Order> getOrderWithItems(Long orderId) {
		return orderRepository.findByIdWithItems(orderId);
	}

	@Override
	public List<OrderResponse> postOrder(long orderId) {
		Order order = orderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException("Cannot find order with ID: " + orderId));
		order.setState(EOrderState.SHIPPED);
		order.setCompletedAt(OffsetDateTime.now(ZoneId.of("Europe/Budapest")));
		orderRepository.save(order);
		return orderRepository.findAllByStateOrderByCreatedAtDesc(EOrderState.PAID).stream().map(this::orderToOrderResponse).toList();
	}

	@Override
	@Transactional
	@Scheduled(fixedRate = 60000)
	public void handleExpiredOrders() {
		OffsetDateTime expirationTime = OffsetDateTime.now(ZoneId.of("Europe/Budapest")).minusMinutes(15);
		List<Order> expiredOrders = orderRepository.findExpiredOrders(expirationTime);

		expiredOrders.forEach(order -> {
			order.setState(EOrderState.EXPIRED);
			for (OrderedItem item : order.getOrderedItems()) {
				productService.updateStock(item.getProduct().getId(), item.getQuantity());
			}
		});

		orderRepository.saveAll(expiredOrders);
		recentlyExpiredOrders = expiredOrders;
	}

	private OrderResponse orderToOrderResponse(Order order) {
		List<OrderedItemResponse> items = order.getOrderedItems().stream().map(i -> new OrderedItemResponse(i.getProduct().getId(), i.getQuantity(), i.getCurrentPrice().multiply(BigDecimal.valueOf(i.getQuantity())))).toList();
		return new OrderResponse(
			order.getId(),
			order.getTotalPrice(),
			order.getState(),
			items,
			order.getCreatedAt(),
			order.getPaidAt(),
			order.getCompletedAt(),
			order.getCustomerEmail(),
			order.getCustomerName(),
			order.getCustomerPhoneNumber(),
			order.getAddressPostalCode(),
			order.getAddressCounty(),
			order.getAddressCity(),
			order.getAddressStreet(),
			order.getAddressHouseNumber(),
			order.getAdditionalInfo()
		);
	}
}
