package org.backend.repository;

import org.backend.model.Discount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Repository
public interface DiscountRepository extends JpaRepository<Discount, Long> {
	@Query("""
		SELECT discount
		FROM Discount discount
		WHERE discount.active = TRUE
		AND discount.startTime <= :now
		AND discount.endTime > :now
	""")
	List<Discount> findActiveDiscounts(@Param("now") LocalDateTime now);

	@Modifying
	@Query("""
		UPDATE Discount discount
		SET discount.active = FALSE
		WHERE discount.endTime <= :now
	""")
	void deactivateExpiredDiscounts(@Param("now") LocalDateTime now);

	@Query("""
		SELECT discount
		FROM Discount discount
		WHERE discount.active = TRUE
		AND (
			(discount.appliesTo = org.backend.model.EAppliesTo.PRODUCT AND discount.target = :productId)
			OR
			(discount.appliesTo = org.backend.model.EAppliesTo.CATEGORY AND discount.target = :categoryId)
		)
		ORDER BY discount.value DESC
	""")
	List<Discount> getDiscounts(@Param("productId") long productId, @Param("categoryId") long categoryId);

	@Query("""
		SELECT discount
		FROM Discount discount
		WHERE discount.active = TRUE 
		AND (
			(discount.appliesTo = org.backend.model.EAppliesTo.PRODUCT AND discount.target IN :productIds)
			OR
			(discount.appliesTo = org.backend.model.EAppliesTo.CATEGORY AND discount.target IN :categoryIds)
		)
		ORDER BY discount.value DESC
	""")
	List<Discount> getDiscountsForProducts(@Param("productIds") Set<Long> productIds, @Param("categoryIds") Set<Long> categoryIds);
}
