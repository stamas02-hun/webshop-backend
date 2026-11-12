package org.backend.controller;

import lombok.RequiredArgsConstructor;
import org.backend.payload.response.PaymentIntentResponse;
import org.backend.payload.response.PaymentStatusResponse;
import org.backend.service.StripePaymentService;
import org.backend.service.UserDetailsImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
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
    public ResponseEntity<PaymentIntentResponse> initPayment(
            @PathVariable long orderId,
            Authentication authentication
    ) {
        Long userId = getAuthenticatedUserId(authentication);
        PaymentIntentResponse response = stripePaymentService.initPayment(orderId, userId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/orders/{orderId}/status")
    public ResponseEntity<PaymentStatusResponse> getPaymentStatus(
            @PathVariable long orderId,
            Authentication authentication
    ) {
        Long userId = getAuthenticatedUserId(authentication);
        return ResponseEntity.ok(stripePaymentService.getPaymentStatus(orderId, userId));
    }

    private Long getAuthenticatedUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof UserDetailsImpl user) {
            return user.getId();
        }

        return null;
    }
}
