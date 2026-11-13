package org.backend.payload.request;

import lombok.Getter;

@Getter
public class CreateReviewRequest {
    private short rating;
    private String comment;
}
