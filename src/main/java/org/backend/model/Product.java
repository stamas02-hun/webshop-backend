package org.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "products")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Product {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	@ManyToOne
	@JoinColumn(name = "CATEGORY_ID")
	private SubCategory category;

	@ManyToOne
	@JoinColumn(name = "BRAND_ID")
	private Brand brand;

	private String name;

	private String description;

	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(
			name = "products_pictures",
			joinColumns = {@JoinColumn(name = "PRODUCT_ID", referencedColumnName = "ID", nullable = false)},
			inverseJoinColumns = {@JoinColumn(name = "PICTURE_ID", referencedColumnName = "ID", nullable = false)}
	)
	@OrderBy("id ASC")
	private Set<Picture> pictures = new HashSet<>();

	private int price;

	//private int discount = 0;

	private int stock;
}
