package org.backend.payload.response;

import lombok.Getter;
import lombok.Setter;
import org.backend.model.Brand;
import org.backend.model.Picture;
import org.backend.model.Product;
import org.backend.model.SubCategory;

import java.util.List;
import java.util.Set;

@Getter
@Setter
public class ProductDto {
	private long id;

	private SubCategory category;

	private Brand brand;

	private String name;

	private String description;

	private Set<Picture> pictures;

	private int price;

	private Double discount = null;

	private Double discountedPrice = null;

	private int stock;

	public ProductDto(Product product) {
		this.id = product.getId();
		this.category = product.getCategory();
		this.brand = product.getBrand();
		this.name = product.getName();
		this.description = product.getDescription();
		this.pictures = product.getPictures();
		this.price = product.getPrice();
		this.stock = product.getStock();
	}
}
