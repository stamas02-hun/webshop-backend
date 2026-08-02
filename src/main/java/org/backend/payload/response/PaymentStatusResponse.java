package org.backend.payload.response;

import org.backend.model.EOrderState;
import org.backend.model.EPaymentStatus;

public record PaymentStatusResponse(
        long orderId,
        EOrderState orderState,
        EPaymentStatus paymentStatus
) {}
