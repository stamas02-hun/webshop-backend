package org.backend.repository;

import org.backend.model.Discount;
import org.backend.payload.response.DiscountResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

@Repository
public interface DiscountRepository extends JpaRepository<Discount, Long> {
	@Query("""
		SELECT
			discount.id AS id,
			discount.value AS value,
			discount.appliesTo AS appliesTo,
			discount.startTime AS startTime,
			discount.endTime AS endTime,
			discount.target AS targetId,
			CASE
				WHEN discount.appliesTo = 'PRODUCT' THEN product.name
				WHEN discount.appliesTo = 'CATEGORY' THEN subCategory.name
			END AS targetName
		FROM Discount discount
		LEFT JOIN Product product
			ON discount.appliesTo = 'PRODUCT'
			AND product.id = discount.target
		LEFT JOIN SubCategory subCategory
			ON discount.appliesTo = 'CATEGORY'
				AND subCategory.id = discount.target
		WHERE discount.active = TRUE
		AND discount.disabled = FALSE
		AND discount.startTime <= :now
		AND discount.endTime > :now
	""")
	Page<DiscountResponse> findActiveDiscounts(@Param("now") OffsetDateTime now, Pageable pageable);

	@Query("""
		SELECT
			discount.id AS id,
			discount.value AS value,
			discount.appliesTo AS appliesTo,
			discount.startTime AS startTime,
			discount.endTime AS endTime,
			discount.target AS targetId,
			CASE
				WHEN discount.appliesTo = 'PRODUCT' THEN product.name
				WHEN discount.appliesTo = 'CATEGORY' THEN subCategory.name
			END AS targetName
		FROM Discount discount
		LEFT JOIN Product product
			ON discount.appliesTo = 'PRODUCT'
			AND product.id = discount.target
		LEFT JOIN SubCategory subCategory
			ON discount.appliesTo = 'CATEGORY'
				AND subCategory.id = discount.target
		WHERE discount.disabled = FALSE
		AND discount.startTime > :now
	""")
	Page<DiscountResponse> findFutureDiscounts(@Param("now") OffsetDateTime now, Pageable pageable);

	@Query("""
		SELECT
			discount.id AS id,
			discount.value AS value,
			discount.appliesTo AS appliesTo,
			discount.startTime AS startTime,
			discount.endTime AS endTime,
			discount.target AS targetId,
			CASE
				WHEN discount.appliesTo = 'PRODUCT' THEN product.name
				WHEN discount.appliesTo = 'CATEGORY' THEN subCategory.name
			END AS targetName
			FROM Discount discount
			LEFT JOIN Product product
				ON discount.appliesTo = 'PRODUCT' AND product.id = discount.target
			LEFT JOIN SubCategory subCategory
				ON discount.appliesTo = 'CATEGORY' AND subCategory.id = discount.target
			WHERE discount.disabled = FALSE 
			AND discount.endTime > :now
	""")
	List<DiscountResponse> findRelevantDiscounts(@Param("now") OffsetDateTime now);

	@Query("""
		SELECT discount FROM Discount discount
		WHERE discount.disabled = FALSE
		AND (
			(discount.active = TRUE AND discount.endTime <= :now)
			OR
			(discount.active = FALSE AND discount.startTime <= :now AND discount.endTime > :now)
			)
	""")
	List<Discount> findAllDiscountsToBeValidated(@Param("now") OffsetDateTime now);

	@Modifying
	@Query("""
		UPDATE Discount discount
		SET discount.active = FALSE
		WHERE discount.endTime <= :now
	""")
	void deactivateExpiredDiscounts(@Param("now") OffsetDateTime now);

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

	int countAllByActiveTrue();
}
