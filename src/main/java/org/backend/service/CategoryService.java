package org.backend.service;

import org.backend.model.Category;

import java.util.List;

public interface CategoryService {
	Category getCategoryById(long id);

	List<Category> getAllCategories();

	Category saveCategory(Category category);
}
