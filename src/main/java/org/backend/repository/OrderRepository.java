package org.backend.repository;

import org.backend.model.EOrderState;
import org.backend.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT order FROM Order order WHERE order.id = :id")
	Optional<Order> findByIdForPayment(@Param("id") long id);

	List<Order> findAllByUserIdOrderByCreatedAtDesc(long userId);

	@Query("""
		SELECT order FROM Order order
		LEFT JOIN FETCH order.orderedItems
		WHERE order.user.id = :userId
		ORDER BY order.createdAt DESC
	""")
	List<Order> findUserOrders(@Param("userId") long userId);

	@Query("""
		SELECT order FROM Order order
		LEFT JOIN FETCH order.orderedItems
		WHERE order.id = :id
	""")
	Optional<Order> findByIdWithItems(@Param("id") Long id);

	List<Order> findAllByStateOrderByCreatedAtDesc(EOrderState state);

	@Query("""
		SELECT order FROM Order order
		LEFT JOIN FETCH order.orderedItems orderedItems
		LEFT JOIN FETCH orderedItems.product
		WHERE order.state = 'AWAITING_PAYMENT'
		AND order.createdAt < :expirationDateTime
	""")
	List<Order> findExpiredOrders(@Param("expirationDateTime") OffsetDateTime expirationDateTime);
}
