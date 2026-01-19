package org.backend.payload.response;

import org.backend.model.EOrderState;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

public record OrderResponse(long orderId, BigDecimal totalPrice, EOrderState state, List<OrderedItemResponse> items) implements Serializable { }
