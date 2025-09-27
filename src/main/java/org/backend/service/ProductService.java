package org.backend.service;

import org.backend.model.Product;
import org.backend.payload.request.ProductEditRequest;
import org.backend.payload.request.ProductRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {
	Page<Product> getAllProducts(Pageable pageable);

	Product getProductById(long id);

	Product newProduct(ProductRequest productRequest);

	Product editProduct(ProductEditRequest productEditRequest);

	Page<Product> searchProducts(String searchText, Pageable pageable);

	Page<Product> getProductsBySubCategory(long categoryId, Pageable pageable);

	Page<Product> searchProductsWithCategory(long categoryId, String searchText, Pageable pageable);

	Page<Product> getProductsByBrand(long brandId, Pageable pageable);

	Page<Product> searchProductsWithBrand(long brandId, String searchText, Pageable pageable);

	void deleteProduct(long id);

	Product setProductsPictures(long productId, List<Long> pictureIds);

	int updateStock(long productId, int stock);
}