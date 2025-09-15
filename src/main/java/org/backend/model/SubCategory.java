package org.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "subcategories")
public class SubCategory {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	private String name;
}
