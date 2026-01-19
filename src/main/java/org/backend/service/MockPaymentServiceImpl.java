package org.backend.service;

import org.backend.model.EPaymentStatus;
import org.backend.model.Order;
import org.backend.model.Payment;
import org.springframework.stereotype.Service;

@Service
public class MockPaymentServiceImpl implements MockPaymentService {
	@Override
	public Payment processPayment(Order order) {
		Payment payment = new Payment(order);
		payment.setStatus(Math.random() >= 0.25 ? EPaymentStatus.SUCCESSFUL : EPaymentStatus.FAILED);
		payment.setTransactionId(payment.getStatus().equals(EPaymentStatus.SUCCESSFUL) ? order.getId() + "-" + System.currentTimeMillis() : null);
		return payment;
	}
}
