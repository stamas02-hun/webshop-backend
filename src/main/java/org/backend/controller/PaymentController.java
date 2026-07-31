package org.backend.controller;

import lombok.RequiredArgsConstructor;
import org.backend.payload.response.PaymentIntentResponse;
import org.backend.service.StripePaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final StripePaymentService stripePaymentService;

    @PostMapping("/orders/{orderId}/intent")
    public ResponseEntity<PaymentIntentResponse> initPayment(@PathVariable long orderId) {
        PaymentIntentResponse response = stripePaymentService.initPayment(orderId);

        return ResponseEntity.ok(response);
    }
}
