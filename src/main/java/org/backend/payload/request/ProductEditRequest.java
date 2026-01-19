package org.backend.payload.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProductEditRequest {
	private long id;

	private String name;

	private String description;

	private BigDecimal price;
}
