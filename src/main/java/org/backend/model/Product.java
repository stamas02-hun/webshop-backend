package org.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@NamedEntityGraph(
		name = "Product.withBrandAndSubcategoryAndPictures",
		attributeNodes = {
				@NamedAttributeNode("brand"),
				@NamedAttributeNode("category"),
				@NamedAttributeNode("pictures")
		}
)
@Table(name = "products")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Product {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "CATEGORY_ID")
	private SubCategory category;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "BRAND_ID")
	private Brand brand;

	private String name;

	private String description;

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "products_pictures",
			joinColumns = {@JoinColumn(name = "PRODUCT_ID", referencedColumnName = "ID", nullable = false)},
			inverseJoinColumns = {@JoinColumn(name = "PICTURE_ID", referencedColumnName = "ID", nullable = false)}
	)
	@OrderBy("id ASC")
	private Set<Picture> pictures = new HashSet<>();

	private BigDecimal price;

	private int stock;

	private boolean featured;

	private boolean listed = true;
}
