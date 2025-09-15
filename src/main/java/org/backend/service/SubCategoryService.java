package org.backend.service;

import org.backend.model.SubCategory;
import org.backend.payload.request.SubCategoryRequest;

public interface SubCategoryService {
	SubCategory getSubCategoryById(long id);

	SubCategory newSubCategory(SubCategoryRequest subCategoryRequest);

	void deleteSubCategory(long id);
}
