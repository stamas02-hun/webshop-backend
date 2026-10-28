package org.backend.aspect;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.backend.aspect.utils.RequestUtils;
import org.backend.model.Discount;
import org.backend.model.EPaymentStatus;
import org.backend.model.Order;
import org.backend.model.Payment;
import org.backend.payload.request.OrderRequest;
import org.backend.payload.response.CheckoutResponse;
import org.backend.payload.response.DiscountResponse;
import org.backend.payload.response.ProductDto;
import org.backend.service.DiscountServiceImpl;
import org.backend.service.OrderServiceImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;

@Aspect
@Component
@Slf4j(topic = "auditLogger")
@RequiredArgsConstructor
public class AuditLoggingAspect {

	private final OrderServiceImpl orderService;
	private final DiscountServiceImpl discountService;

	/* Cart modifications */
	@After(value = "execution(* org.backend.service.CartService.addProductToCart(..)) && args(userId, productId, quantity)", argNames = "userId, productId, quantity")
	public void logAfterItemAddedToCart(long userId, long productId, int quantity) {
		log.info("Item added to cart: UserID={}, ProductID={}, Quantity={}, IP={}", userId, productId, quantity, RequestUtils.getClientIp());
	}

	@After(value = "execution(* org.backend.service.CartService.removeProductFromCart(..)) && args(userId, productId)", argNames = "userId, productId")
	public void logAfterItemRemovedFromCart(long userId, long productId) {
		log.info("Item removed from cart: UserID={}, ProductID={}, IP={}", userId, productId, RequestUtils.getClientIp());
	}

	@After(value = "execution(* org.backend.service.CartService.clearCart(..)) && args(userId)")
	public void logAfterCartCleared(long userId) {
		log.info("Cart cleared: UserID={}, IP={}", userId, RequestUtils.getClientIp());
	}

	/* Orders */
	@AfterReturning(pointcut = "execution(* org.backend.service.OrderService.handleOrder(..)) && args(orderRequest)", returning = "checkoutResponse", argNames = "orderRequest, checkoutResponse")
	public void logAfterOrderCreation(OrderRequest orderRequest, CheckoutResponse checkoutResponse) {
		log.info("Order created: UserID={}, OrderID={}, IP={}", orderRequest.getUserId() == null ? "GUEST" : orderRequest.getUserId(), checkoutResponse.orderResponse().orderId(), RequestUtils.getClientIp());
	}

	@AfterThrowing(pointcut = "execution(* org.backend.service.OrderService.handleOrder(..)) && args(orderRequest)", throwing = "exception", argNames = "orderRequest, exception")
	public void logAfterFailedOrderCreation(OrderRequest orderRequest, Exception exception) {
		log.warn("Failed to create order: UserID={}, Reason={}, IP={}", orderRequest.getUserId() == null ? "GUEST" : orderRequest.getUserId(), exception.getMessage(), RequestUtils.getClientIp());
	}

	@After(value = "execution(* org.backend.service.OrderService.postOrder(..)) && args(orderId)")
	public void logAfterOrderPosted(long orderId) {
		log.info("Order posted: WorkerID={}, OrderID={}, IP={}", RequestUtils.getActorId(), orderId, RequestUtils.getClientIp());
	}

	@AfterReturning("execution(* org.backend.service.OrderService.handleExpiredOrders(..))")
	public void logAfterOrdersExpired() {
		List<Order> orders = orderService.getRecentlyExpiredOrders();

		orders.forEach(order -> {
			log.info("Order expired: UserID={}, OrderID={}, Source=SCHEDULER", order.getUser() == null ? "GUEST" : order.getUser().getId(), order.getId());
		});
	}

	/* Payment */
	@AfterReturning(pointcut = "execution(* org.backend.service.MockPaymentService.processPayment(..))", returning = "payment")
	public void logAfterPayment(Payment payment) {
		if (payment.getStatus() == EPaymentStatus.SUCCESSFUL) {
			log.info("Successful payment: PaymentID={}, UserID={}, OrderID={}, IP={}", payment.getId(), RequestUtils.getActorId(), payment.getOrder().getId(), RequestUtils.getClientIp());
		}
		else {
			log.warn("Payment failed: PaymentID={}, UserID={}, OrderID={}, IP={}", payment.getId(), RequestUtils.getActorId(), payment.getOrder().getId(), RequestUtils.getClientIp());
		}
	}

	/* Product changes */
	@AfterReturning(pointcut = "execution(* org.backend.service.ProductService.newProduct(..))", returning = "product")
	public void logAfterProductCreated(ProductDto product) {
		log.info("Product created: WorkerID={}, ProductID={}, IP={}", RequestUtils.getActorId(), product.getId(), RequestUtils.getClientIp());
	}

	@AfterReturning(pointcut = "execution(* org.backend.service.ProductService.updateStock(..)) && args(productId, stock)", returning = "newStock", argNames = "productId, stock, newStock")
	public void logAfterStockUpdate(long productId, int stock, int newStock) {
		log.info("Stock updated: WorkerID={}, ProductID={}, Quantity={}, New stock={}, IP={}", RequestUtils.getActorId(), productId, stock, newStock, RequestUtils.getClientIp());
	}

	/* Discounts */
	@AfterReturning(pointcut = "execution(* org.backend.service.DiscountService.newDiscount(..))", returning = "discount")
	public void logAfterDiscountCreated(DiscountResponse discount) {
		log.info("Discount created: WorkerID={}, DiscountID={}, IP={}", RequestUtils.getActorId(), discount.id(), RequestUtils.getClientIp());
	}

	@After(value = "execution(* org.backend.service.DiscountService.disableDiscount(..)) && args(discountId)", argNames = "discountId")
	public void logAfterDiscountCancelled(long discountId) {
		log.info("Discount disabled: WorkerID={}, DiscountID={}, IP={}", RequestUtils.getActorId(), discountId, RequestUtils.getClientIp());
	}

	@After("execution(* org.backend.service.DiscountService.validateDiscounts(..))")
	public void logAfterDiscountsAreValidated() {
		discountService.getRecentlyValidatedDiscounts().forEach(discount -> {
			log.info("Discount {}: DiscountID={}, Source=SCHEDULER", discount.isActive() ? "started" : "expired", discount.getId());
		});
	}
}
