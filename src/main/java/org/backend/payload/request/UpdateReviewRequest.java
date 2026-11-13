package org.backend.payload.request;

import lombok.Getter;

@Getter
public class UpdateReviewRequest {
    private long reviewId;
    private short rating;
    private String comment;
}
