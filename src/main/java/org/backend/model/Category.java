package org.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Category {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	private String name;

	private String icon;

	private String iconImport;

	@OneToMany(fetch = FetchType.EAGER)
	@OrderBy("name ASC")
	@JoinTable (
			name = "categories_subcategories",
			joinColumns = {@JoinColumn(name = "CATEGORY_ID", referencedColumnName = "ID", nullable = false)},
			inverseJoinColumns = {@JoinColumn(name = "SUBCATEGORY_ID", referencedColumnName = "ID", nullable = false)}
	)
	private Set<SubCategory> subCategories;
}
