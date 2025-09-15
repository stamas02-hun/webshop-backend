package org.backend.payload.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BrandRequest {
	private String name;

	private long pictureId;
}
