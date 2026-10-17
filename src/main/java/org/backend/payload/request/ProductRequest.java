package org.backend.payload.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProductRequest {
	private long id;

	private long categoryId;

	private long subCategoryId;

	private long brandId;

	private String name;

	private String description;

	private BigDecimal price;

	private int stock;
}
