package org.backend.payload.response;

import java.io.Serializable;

public record CheckoutResponse(OrderResponse orderResponse, CartDto cartDto) implements Serializable { }
