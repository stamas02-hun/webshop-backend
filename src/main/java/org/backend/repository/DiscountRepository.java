package org.backend.repository;

import org.backend.model.Discount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DiscountRepository extends JpaRepository<Discount, Long> {
	@Query("""
		SELECT discount
		FROM Discount discount
		WHERE discount.active = TRUE
		AND discount.startTime <= :now
		AND discount.endTime > :now
\t""")
	List<Discount> findActiveDiscounts(@Param("now") LocalDateTime now);

	@Modifying
	@Query("""
		UPDATE Discount discount
		SET discount.active = FALSE
		WHERE discount.endTime <= :now
	""")
	void deactivateExpiredDiscounts(@Param("now") LocalDateTime now);
}
