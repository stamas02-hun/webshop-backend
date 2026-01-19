package org.backend.service;

import org.backend.model.Order;
import org.backend.model.Payment;

public interface MockPaymentService {
	public Payment processPayment(Order order);
}
