package org.backend.payload.response;

import lombok.Getter;
import lombok.Setter;
import org.backend.model.Brand;
import org.backend.model.Picture;
import org.backend.model.Product;
import org.backend.model.SubCategory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@Setter
public class ProductDto {
	private long id;

	private Long categoryId;

	private String categoryName;

	private Long brandId;

	private String brandName;

	private String brandPicturePath;

	private String name;

	private String description;

	private Set<String> picturePaths;

	private BigDecimal price;

	private Double discount = null;

	private BigDecimal discountedPrice = null;

	private int stock;

	private boolean featured;

	public ProductDto(Product product) {
		this.id = product.getId();

		if (product.getCategory() != null) {
			this.categoryId = product.getCategory().getId();
			this.categoryName = product.getCategory().getName();
		}

		if (product.getBrand() != null) {
			this.brandId = product.getBrand().getId();
			this.brandName = product.getBrand().getName();
			this.brandPicturePath = product.getBrand().getPicture().getPath();
		}

		this.name = product.getName();
		this.description = product.getDescription();
		this.picturePaths = product.getPictures().stream().map(Picture::getPath).collect(Collectors.toSet());
		this.price = product.getPrice();
		this.stock = product.getStock();
		this.featured = product.isFeatured();
	}
}
