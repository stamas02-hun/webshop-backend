package org.backend.service;

import org.backend.model.ProductReview;
import org.backend.payload.request.CreateReviewRequest;
import org.backend.payload.request.UpdateReviewRequest;

import java.util.List;

public interface ProductReviewService {
    ProductReview createReview(CreateReviewRequest request, long productId, long userId);

    ProductReview updateReview(UpdateReviewRequest request, long userId);

    void deleteReview(long reviewId, long userId);

    List<ProductReview> getProductReviews(long productId);

    double getProductRating(long productId);
}
