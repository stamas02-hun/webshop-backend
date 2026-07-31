package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.model.EPaymentStatus;
import org.backend.model.Order;
import org.backend.model.Payment;
import org.backend.repository.PaymentRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MockPaymentServiceImpl implements MockPaymentService {

	private final PaymentRepository paymentRepository;

	@Override
	public Payment processPayment(Order order) {
		/*Payment payment = new Payment(order);
		payment.setAmount(order.getTotalPrice());
		payment.setStatus(Math.random() >= 0.25 ? EPaymentStatus.SUCCESSFUL : EPaymentStatus.FAILED);
		payment.setTransactionId(payment.getStatus().equals(EPaymentStatus.SUCCESSFUL) ? order.getId() + "-" + System.currentTimeMillis() : null);
		return paymentRepository.save(payment);*/
		return null;
	}
}
