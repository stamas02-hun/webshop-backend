package org.backend.controller;

import lombok.RequiredArgsConstructor;
import org.backend.model.ProductReview;
import org.backend.payload.request.CreateReviewRequest;
import org.backend.payload.request.UpdateReviewRequest;
import org.backend.payload.response.ProductReviewResponse;
import org.backend.service.ProductReviewService;
import org.backend.service.UserDetailsImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ProductReviewController {

    private final ProductReviewService productReviewService;

    @GetMapping("/get")
    public ResponseEntity<List<ProductReviewResponse>> getAllReviewsByProduct(@RequestParam long productId) {
        return ResponseEntity.ok(productReviewService.getProductReviews(productId));
    }

    @GetMapping("/get-rating")
    public ResponseEntity<Double> getRatingByProductRating(@RequestParam long productId) {
        return ResponseEntity.ok(productReviewService.getProductRating(productId));
    }

    @GetMapping("/get-review")
    public ResponseEntity<ProductReviewResponse> getReviewByProductIdAndUserId(@RequestParam long productId, Authentication authentication) {
        UserDetailsImpl user = (UserDetailsImpl) authentication.getPrincipal();

        return ResponseEntity.ok(productReviewService.findByProductIdAndUserId(productId, user.getId()));
    }

    @PostMapping("/new")
    public ResponseEntity<ProductReviewResponse> createReview(@RequestParam("product") long productId, @RequestBody CreateReviewRequest createReviewRequest, Authentication authentication) {
        UserDetailsImpl user = (UserDetailsImpl) authentication.getPrincipal();

        return ResponseEntity.ok(productReviewService.createReview(createReviewRequest, productId, user.getId()));
    }

    @PutMapping("/edit")
    public ResponseEntity<ProductReviewResponse> updateReview(@RequestBody UpdateReviewRequest updateReviewRequest, Authentication authentication) {
        UserDetailsImpl user = (UserDetailsImpl) authentication.getPrincipal();

        return ResponseEntity.ok(productReviewService.updateReview(updateReviewRequest, user.getId()));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteReview(@RequestParam long reviewId, Authentication authentication) {
        UserDetailsImpl user = (UserDetailsImpl) authentication.getPrincipal();
        productReviewService.deleteReview(reviewId, user.getId());

        return ResponseEntity.ok().build();
    }
}
