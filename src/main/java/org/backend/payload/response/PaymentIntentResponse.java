package org.backend.payload.response;

import java.math.BigDecimal;

public record PaymentIntentResponse(
        long orderId,
        String clientSecret,
        BigDecimal amount,
        String currency
) {}
