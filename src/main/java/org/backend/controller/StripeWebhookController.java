package org.backend.controller;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import org.backend.service.StripePaymentService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.stripe.model.Event;

@RestController
@RequestMapping("/payments/stripe")
@RequiredArgsConstructor
public class StripeWebhookController {

    private final StripePaymentService stripePaymentService;

    @Value("${webshop.stripe.webhookSecret}")
    private String webhookSecret;

    @PostMapping("/webhook")
    public ResponseEntity<Void> handleWebhook(@RequestBody String payload, @RequestHeader("Stripe-Signature") String signature) {
        Event event;

        try {
            event = Webhook.constructEvent(payload, signature, webhookSecret);
        } catch (SignatureVerificationException e) {
            return ResponseEntity.badRequest().build();
        }

        StripeObject stripeObject = event.getDataObjectDeserializer().getObject().orElse(null);

        if (!(stripeObject instanceof PaymentIntent intent)) {
            return ResponseEntity.ok().build();
        }

        switch (event.getType()) {
            case "payment_intent.succeeded":
                stripePaymentService.handlePaymentSuccess(intent);
                break;
            case "payment_intent.payment_failed":
                stripePaymentService.handlePaymentFailure(intent);
                break;
            case "payment_intent.canceled":
                stripePaymentService.handlePaymentCancelled(intent);
                break;
            case "payment_intent.processing":
                stripePaymentService.handlePaymentProcessing(intent);
                break;
            default: break;
        }

        return ResponseEntity.ok().build();
    }
}
