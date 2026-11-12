package org.backend.service;

import com.stripe.model.PaymentIntent;
import org.backend.payload.response.PaymentIntentResponse;
import org.backend.payload.response.PaymentStatusResponse;

public interface StripePaymentService {

    PaymentIntentResponse initPayment(long orderId, Long userId);

    PaymentStatusResponse getPaymentStatus(long orderId, Long userId);

    void handlePaymentSuccess(PaymentIntent paymentIntent);

    void handlePaymentProcessing(PaymentIntent paymentIntent);

    void handlePaymentFailure(PaymentIntent paymentIntent);

    void handlePaymentCancelled(PaymentIntent paymentIntent);
}
