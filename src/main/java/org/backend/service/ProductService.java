package org.backend.service;

import org.backend.model.Product;
import org.backend.payload.request.ProductEditRequest;
import org.backend.payload.request.ProductRequest;
import org.backend.payload.response.ProductDto;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {
	Page<ProductDto> getAllProducts(Pageable pageable);

	Product getProductById(Long id);

	ProductDto getProductDtoById(long id);

	ProductDto newProduct(ProductRequest productRequest);

	ProductDto editProduct(ProductEditRequest productEditRequest);

	Page<ProductDto> searchProducts(String searchText, Pageable pageable);

	Page<ProductDto> getProductsBySubCategory(long categoryId, Pageable pageable);

	Page<ProductDto> searchProductsWithCategory(long categoryId, String searchText, Pageable pageable);

	Page<ProductDto> getProductsByBrand(long brandId, Pageable pageable);

	Page<ProductDto> searchProductsWithBrand(long brandId, String searchText, Pageable pageable);

	String deleteProduct(long id);

	ProductDto setProductsPictures(long productId, List<Long> pictureIds);

	int updateStock(long productId, int stock);

	Page<ProductDto> getFeaturedProducts(Pageable pageable);

	ProductDto toggleProductFeaturedStatus(long productId);

	List<ProductDto> getFeaturedProducts(Limit limit);
}