package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.exception.ProductNotFoundException;
import org.backend.model.Brand;
import org.backend.model.Product;
import org.backend.model.SubCategory;
import org.backend.payload.request.ProductEditRequest;
import org.backend.payload.request.ProductRequest;
import org.backend.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
	private final ProductRepository productRepository;
	private final SubCategoryServiceImpl subCategoryService;
	private final BrandServiceImpl brandService;

	@Override
	public Page<Product> getAllProducts(Pageable pageable) {
		return productRepository.findAll(pageable);
	}

	@Override
	public Product getProductById(long id) {
		return productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException("Product (ID=" + id + ") not found"));
	}

	@Override
	public Product newProduct(ProductRequest productRequest) {
		SubCategory subCategory = subCategoryService.getSubCategoryById(productRequest.getSubCategoryId());
		Brand brand = brandService.findById(productRequest.getBrandId());

		Product product = new Product();
		product.setName(productRequest.getName());
		product.setDescription(productRequest.getDescription());
		product.setPrice(productRequest.getPrice());
		product.setStock(productRequest.getStock());
		product.setCategory(subCategory);
		product.setBrand(brand);
		return productRepository.save(product);
	}

	@Override
	public Product editProduct(ProductEditRequest productEditRequest) {
		Product product = productRepository.findById(productEditRequest.getId()).orElseThrow(() -> new ProductNotFoundException("Product (ID=" + productEditRequest.getId() + ") not found"));

		product.setName(productEditRequest.getName());
		product.setDescription(productEditRequest.getDescription());
		product.setPrice(productEditRequest.getPrice());

		return productRepository.save(product);
	}

	@Override
	public Page<Product> searchProducts(String searchText, Pageable pageable) {
		return productRepository.findAllByNameLike(searchText, pageable);
	}

	@Override
	public Page<Product> getProductsBySubCategory(long categoryId, Pageable pageable) {
		SubCategory subCategory = subCategoryService.getSubCategoryById(categoryId);
		return productRepository.findAllByCategory(subCategory, pageable);
	}

	@Override
	public Page<Product> getProductsByBrand(long brandId, Pageable pageable) {
		Brand brand = brandService.findById(brandId);
		return productRepository.findAllByBrand(brand, pageable);
	}

	@Override
	public void deleteProduct(long id) {
		Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException("Product (ID=" + id + ") not found"));
		productRepository.delete(product);
	}
}
