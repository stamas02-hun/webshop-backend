package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.exception.CategoryNotFoundException;
import org.backend.model.Category;
import org.backend.model.SubCategory;
import org.backend.payload.request.SubCategoryRequest;
import org.backend.repository.SubCategoryRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SubCategoryServiceImpl implements SubCategoryService {

	private final SubCategoryRepository subCategoryRepository;
	private final CategoryServiceImpl categoryService;

	@Override
	public SubCategory getSubCategoryById(long id) {
		return subCategoryRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException("Subcategory (ID=" + id + ") not found"));
	}

	@Override
	public SubCategory newSubCategory(SubCategoryRequest subCategoryRequest) {
		Category category = categoryService.getCategoryById(subCategoryRequest.getCategoryId());
		SubCategory subCategory = subCategoryRepository.save(new SubCategory(subCategoryRequest.getName()));
		category.getSubCategories().add(subCategory);
		categoryService.saveCategory(category);
		return subCategoryRepository.save(subCategory);
	}

	@Override
	public void deleteSubCategory(long id) {
		SubCategory subCategory = getSubCategoryById(id);
		subCategoryRepository.delete(subCategory);
	}
}
