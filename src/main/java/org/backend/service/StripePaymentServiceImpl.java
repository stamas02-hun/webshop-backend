package org.backend.service;

import com.stripe.StripeClient;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.net.RequestOptions;
import com.stripe.param.PaymentIntentCreateParams;
import lombok.RequiredArgsConstructor;
import org.backend.exception.OrderNotFoundException;
import org.backend.exception.StripePaymentException;
import org.backend.model.EOrderState;
import org.backend.model.EPaymentStatus;
import org.backend.model.Order;
import org.backend.model.Payment;
import org.backend.payload.response.PaymentIntentResponse;
import org.backend.payload.response.PaymentStatusResponse;
import org.backend.repository.OrderRepository;
import org.backend.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import org.springframework.security.access.AccessDeniedException;

@Service
@RequiredArgsConstructor
public class StripePaymentServiceImpl implements StripePaymentService {

    private final StripeClient stripeClient;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    @Value("${webshop.stripe.currency}")
    private String currency;

    @Override
    @Transactional
    public PaymentIntentResponse initPayment(long orderId, Long userId) {
        Order order = orderRepository.findByIdForPayment(orderId).orElseThrow(() -> new OrderNotFoundException("Order with id " + orderId + " not found"));

        verifyOrderOwner(order, userId);

        if (order.getState() != EOrderState.AWAITING_PAYMENT) {
            throw new IllegalStateException("Order with id " + orderId + " is not in AWAITING_PAYMENT");
        }

        Payment payment = paymentRepository
                .findFirstByOrderIdOrderByCreatedAtDesc(orderId).orElseGet(() -> {
                    Payment newPayment = new Payment(order, currency);
                    return paymentRepository.save(newPayment);
                });

        if (payment.getProviderPaymentId() != null) {
            PaymentIntent existingIntent = retrievePaymentIntent(payment.getProviderPaymentId());

            return toResponse(order, existingIntent);
        }

        long amountInMinorUnits = toMinorUnits(order.getTotalPrice());

        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amountInMinorUnits)
                .setCurrency(currency.toLowerCase())
                .setReceiptEmail(order.getCustomerEmail())
                .putMetadata("order_id", Long.toString(orderId))
                .addPaymentMethodType("card")
                .build();

        RequestOptions requestOptions = RequestOptions.builder()
                .setIdempotencyKey("order-" + order.getId() + "-payment")
                .build();

        try {
            PaymentIntent paymentIntent = stripeClient.v1().paymentIntents().create(params, requestOptions);

            payment.setProviderPaymentId(paymentIntent.getId());
            payment.setAmount(order.getTotalPrice());
            payment.setCurrency(currency);
            payment.setStatus(EPaymentStatus.PENDING);
            payment.setUpdatedAt(LocalDateTime.now());

            paymentRepository.save(payment);

            return toResponse(order, paymentIntent);
        } catch (StripeException e) {
            throw new StripePaymentException("Could not initialize Stripe payment", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentStatusResponse getPaymentStatus(long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order with id " + orderId + " not found"));

        verifyOrderOwner(order, userId);

        EPaymentStatus paymentStatus = paymentRepository
                .findFirstByOrderIdOrderByCreatedAtDesc(orderId)
                .map(Payment::getStatus)
                .orElse(null);

        return new PaymentStatusResponse(orderId, order.getState(), paymentStatus);
    }

    @Override
    @Transactional
    public void handlePaymentSuccess(PaymentIntent paymentIntent) {
        Payment payment = findPayment(paymentIntent);

        if (payment.getStatus().equals(EPaymentStatus.SUCCESSFUL)) {
            return;
        }

        validatePaymentIntent(payment, paymentIntent);

        Order order = payment.getOrder();

        if (order.getState() != EOrderState.AWAITING_PAYMENT) {
            throw new IllegalStateException("Payment succeeded for order in state " + order.getState());
        }

        payment.setStatus(EPaymentStatus.SUCCESSFUL);
        payment.setFailureCode(null);
        payment.setFailureMessage(null);
        payment.setUpdatedAt(LocalDateTime.now());

        order.setState(EOrderState.PAID);
        order.setPaidAt(OffsetDateTime.now());

        paymentRepository.save(payment);
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public void handlePaymentProcessing(PaymentIntent paymentIntent) {
        Payment payment = findPayment(paymentIntent);

        if (payment.getStatus() != EPaymentStatus.SUCCESSFUL) {
            // EPaymentStatus.PROCESSING ?
            payment.setStatus(EPaymentStatus.PENDING);
            payment.setUpdatedAt(LocalDateTime.now());
            paymentRepository.save(payment);
        }
    }

    @Override
    @Transactional
    public void handlePaymentFailure(PaymentIntent paymentIntent) {
        Payment payment = findPayment(paymentIntent);

        if (payment.getStatus() == EPaymentStatus.SUCCESSFUL) {
            return;
        }

        payment.setStatus(EPaymentStatus.FAILED);
        payment.setUpdatedAt(LocalDateTime.now());

        if (paymentIntent.getLastPaymentError() != null) {
            payment.setFailureCode(paymentIntent.getLastPaymentError().getCode());
            payment.setFailureMessage(paymentIntent.getLastPaymentError().getMessage());
        }

        paymentRepository.save(payment);
    }

    @Override
    @Transactional
    public void handlePaymentCancelled(PaymentIntent paymentIntent) {
        Payment payment = findPayment(paymentIntent);

        if (payment.getStatus() != EPaymentStatus.SUCCESSFUL) {
            //EPaymentStatus.CANCELLED ?
            payment.setStatus(EPaymentStatus.FAILED);
            payment.setUpdatedAt(LocalDateTime.now());
            paymentRepository.save(payment);
        }
    }

    private Payment findPayment(PaymentIntent paymentIntent) {
        return paymentRepository
                .findAndLockByProviderPaymentId(paymentIntent.getId())
                .orElseThrow(() -> new IllegalStateException("Payment with id " + paymentIntent.getId() + " not found"));
    }

    private PaymentIntent retrievePaymentIntent(String paymentIntentId) {
        try {
            return stripeClient.v1().paymentIntents().retrieve(paymentIntentId);
        } catch (StripeException e) {
            throw new StripePaymentException("Could not retrieve Stripe payment intent", e);
        }
    }

    private void validatePaymentIntent(Payment payment, PaymentIntent paymentIntent) {
        long expectedAmount = toMinorUnits(payment.getAmount());

        if (!Long.valueOf(expectedAmount).equals(paymentIntent.getAmount())) {
            throw new IllegalStateException("Stripe payment amount does not match order amount");
        }

        if (!payment.getCurrency().equalsIgnoreCase(paymentIntent.getCurrency())) {
            throw new IllegalStateException("Stripe payment currency does not match order currency");
        }

        if (!Long.toString(payment.getOrder().getId()).equals(paymentIntent.getMetadata().get("order_id"))) {
            throw new IllegalStateException("Stripe payment does not match the stored order");
        }
    }

    private void verifyOrderOwner(Order order, Long userId) {
        if (order.getUser() == null && userId == null) {
            return;
        }

        if (order.getUser() == null || userId == null || order.getUser().getId() != userId) {
            throw new AccessDeniedException("Order does not belong to the authenticated user");
        }
    }

    private PaymentIntentResponse toResponse(Order order, PaymentIntent paymentIntent) {
        return new PaymentIntentResponse(order.getId(), paymentIntent.getClientSecret(), order.getTotalPrice(), paymentIntent.getCurrency().toUpperCase());
    }

    private long toMinorUnits(BigDecimal amount) {
        // adjust price to Stripe expected input
        return amount
                .setScale(2, RoundingMode.UNNECESSARY)
                .movePointRight(2)
                .longValueExact();
    }
}
