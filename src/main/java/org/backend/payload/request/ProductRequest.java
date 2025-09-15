package org.backend.payload.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductRequest {
	private long categoryId;

	private long subCategoryId;

	private long brandId;

	private String name;

	private String description;

	private int price;

	private int stock;
}
