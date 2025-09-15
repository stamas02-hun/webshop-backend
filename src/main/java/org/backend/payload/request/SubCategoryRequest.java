package org.backend.payload.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubCategoryRequest {
	private String name;

	private long categoryId;
}
