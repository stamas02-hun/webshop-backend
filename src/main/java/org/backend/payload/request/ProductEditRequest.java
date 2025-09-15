package org.backend.payload.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductEditRequest {
	private long id;

	private String name;

	private String description;

	private int price;
}
