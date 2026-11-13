package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.exception.ForbiddenReviewEditRequestException;
import org.backend.exception.ReviewNotFoundException;
import org.backend.model.ProductReview;
import org.backend.payload.request.CreateReviewRequest;
import org.backend.payload.request.UpdateReviewRequest;
import org.backend.payload.response.ProductReviewResponse;
import org.backend.repository.ProductReviewRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductReviewServiceImpl implements ProductReviewService {

    private final ProductReviewRepository productReviewRepository;
    private final ProductService productService;
    private final UserService userService;

    @Override
    public ProductReviewResponse createReview(CreateReviewRequest request, long productId, long userId) {
        ProductReview productReview = new ProductReview();
        productReview.setProduct(productService.getProductById(productId));
        productReview.setUser(userService.getUser(userId));
        productReview.setRating(request.getRating());
        productReview.setComment(request.getComment());
        productReview.setCreatedAt(OffsetDateTime.now());
        productReview.setUpdatedAt(OffsetDateTime.now());

        return new ProductReviewResponse(productReviewRepository.save(productReview));
    }

    @Override
    public ProductReviewResponse updateReview(UpdateReviewRequest request, long userId) {
        ProductReview productReview = productReviewRepository.findById(request.getReviewId()).orElseThrow(() -> new ReviewNotFoundException("Review not found in database"));

        if (productReview.getUser().getId() != userId) {
            throw new ForbiddenReviewEditRequestException("This review was written by another user");
        }

        productReview.setRating(request.getRating());
        productReview.setComment(request.getComment());
        productReview.setUpdatedAt(OffsetDateTime.now());

        return new ProductReviewResponse(productReviewRepository.save(productReview));
    }

    @Override
    public void deleteReview(long reviewId, long userId) {
        ProductReview productReview = productReviewRepository.findById(reviewId).orElseThrow(() -> new ReviewNotFoundException("Review not found in database"));

        if (productReview.getUser().getId() != userId) {
            throw new ForbiddenReviewEditRequestException("This review was written by another user");
        }

        productReviewRepository.delete(productReview);
    }

    @Override
    public List<ProductReviewResponse> getProductReviews(long productId) {
        return productReviewRepository.findByProductIdOrderByUpdatedAtDesc(productId).stream().map(ProductReviewResponse::new).toList();
    }

    @Override
    public double getProductRating(long productId) {
        return productReviewRepository.getAverageRating(productId);
    }

    @Override
    public ProductReviewResponse findByProductIdAndUserId(long productId, long userId) {
        Optional<ProductReview> productReview = productReviewRepository.findByProductIdAndUserId(productId, userId);
        if (productReview.isEmpty()) {
            throw new ReviewNotFoundException("Review not found in database");
        }

        return new ProductReviewResponse(productReview.get());
    }
}
