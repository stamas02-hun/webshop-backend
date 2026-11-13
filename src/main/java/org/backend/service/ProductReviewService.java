package org.backend.service;

import org.backend.payload.request.CreateReviewRequest;
import org.backend.payload.request.UpdateReviewRequest;
import org.backend.payload.response.ProductReviewResponse;

import java.util.List;

public interface ProductReviewService {
    ProductReviewResponse createReview(CreateReviewRequest request, long productId, long userId);

    ProductReviewResponse updateReview(UpdateReviewRequest request, long userId);

    void deleteReview(long reviewId, long userId);

    List<ProductReviewResponse> getProductReviews(long productId);

    double getProductRating(long productId);

    ProductReviewResponse findByProductIdAndUserId(long productId, long userId);
}
