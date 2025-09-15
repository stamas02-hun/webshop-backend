package org.backend.service;

import lombok.AllArgsConstructor;
import org.backend.exception.CategoryNotFoundException;
import org.backend.model.Category;
import org.backend.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class CategoryServiceImpl implements CategoryService {

	private final CategoryRepository categoryRepository;

	@Override
	public Category getCategoryById(long id) {
		return categoryRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException("Category (ID=" + id + ") not found"));
	}

	@Override
	public List<Category> getAllCategories() {
		return categoryRepository.findAll();
	}

	@Override
	public Category saveCategory(Category category) {
		return categoryRepository.save(category);
	}
}
