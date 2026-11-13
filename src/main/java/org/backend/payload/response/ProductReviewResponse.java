package org.backend.payload.response;

import lombok.Getter;
import lombok.Setter;
import org.backend.model.ProductReview;

import java.time.OffsetDateTime;

@Setter
@Getter
public class ProductReviewResponse {
    private long id;
    private String userName;
    private String productName;
    private String productThumbnail;
    private short rating;
    private String comment;
    private OffsetDateTime createdDate;
    private OffsetDateTime updatedDate;

    public ProductReviewResponse(ProductReview review) {
        this.id = review.getId();
        this.userName = review.getUser().getUsername();
        this.productName = String.format("%s %s", review.getProduct().getBrand().getName(), review.getProduct().getName());
        this.productThumbnail = review.getProduct().getPictures().stream().toList().getFirst().getPathSm();
        this.rating = review.getRating();
        this.comment = review.getComment();
        this.createdDate = review.getCreatedAt();
        this.updatedDate = review.getUpdatedAt();
    }
}
