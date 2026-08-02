package org.backend.repository;

import org.backend.model.Payment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    Optional<Payment> findFirstByOrderIdOrderByCreatedAtDesc(long orderId);

    Optional<Payment> findByProviderPaymentId(String providerPaymentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT payment
        FROM Payment payment
        JOIN FETCH payment.order
        WHERE payment.providerPaymentId = :providerPaymentId
        """)
    Optional<Payment> findAndLockByProviderPaymentId(
            @Param("providerPaymentId") String providerPaymentId
    );

    boolean existsByProviderPaymentId(String providerPaymentId);
}
