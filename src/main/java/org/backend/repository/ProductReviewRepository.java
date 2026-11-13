package org.backend.repository;

import org.backend.model.ProductReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {
    List<ProductReview> findByProductIdOrderByUpdatedAtDesc(long id);

    @Query("""
        SELECT AVG(r.rating)
        FROM ProductReview r
        WHERE r.product.id = :productId      
    """)
    Double getAverageRating(long productId);

    long countByProductId(long productId);

    Optional<ProductReview> findByProductIdAndUserId(long productId, long reviewUserId);
}
