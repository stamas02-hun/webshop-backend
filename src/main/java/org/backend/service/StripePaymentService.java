package org.backend.service;

import com.stripe.model.PaymentIntent;
import org.backend.payload.response.PaymentIntentResponse;

public interface StripePaymentService {

    PaymentIntentResponse initPayment(long orderId);

    void handlePaymentSuccess(PaymentIntent paymentIntent);

    void handlePaymentProcessing(PaymentIntent paymentIntent);

    void handlePaymentFailure(PaymentIntent paymentIntent);

    void handlePaymentCancelled(PaymentIntent paymentIntent);
}
