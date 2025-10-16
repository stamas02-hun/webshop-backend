package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.exception.ProductNotFoundException;
import org.backend.model.Brand;
import org.backend.model.Picture;
import org.backend.model.Product;
import org.backend.model.SubCategory;
import org.backend.payload.request.ProductEditRequest;
import org.backend.payload.request.ProductRequest;
import org.backend.payload.response.ProductDto;
import org.backend.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
	private final ProductRepository productRepository;
	private final SubCategoryServiceImpl subCategoryService;
	private final BrandServiceImpl brandService;
	private final PictureServiceImpl pictureService;

	@Override
	public Page<ProductDto> getAllProducts(Pageable pageable) {
		return productRepository.findAll(pageable).map(ProductDto::new);
	}

	@Override
	public ProductDto getProductById(long id) {
		return new ProductDto(productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException("Product (ID=" + id + ") not found")));
	}

	@Override
	public ProductDto newProduct(ProductRequest productRequest) {
		SubCategory subCategory = subCategoryService.getSubCategoryById(productRequest.getSubCategoryId());
		Brand brand = brandService.findById(productRequest.getBrandId());

		Product product = new Product();
		product.setName(productRequest.getName());
		product.setDescription(productRequest.getDescription());
		product.setPrice(productRequest.getPrice());
		product.setStock(productRequest.getStock());
		product.setCategory(subCategory);
		product.setBrand(brand);
		return new ProductDto(productRepository.save(product));
	}

	@Override
	public ProductDto editProduct(ProductEditRequest productEditRequest) {
		Product product = productRepository.findById(productEditRequest.getId()).orElseThrow(() -> new ProductNotFoundException("Product (ID=" + productEditRequest.getId() + ") not found"));

		product.setName(productEditRequest.getName());
		product.setDescription(productEditRequest.getDescription());
		product.setPrice(productEditRequest.getPrice());

		return new ProductDto(productRepository.save(product));
	}

	@Override
	public Page<ProductDto> searchProducts(String searchText, Pageable pageable) {
		return productRepository.searchByBrandAndOrName(searchText, pageable).map(ProductDto::new);
	}

	@Override
	public Page<ProductDto> getProductsBySubCategory(long categoryId, Pageable pageable) {
		SubCategory subCategory = subCategoryService.getSubCategoryById(categoryId);
		return productRepository.findAllByCategory(subCategory, pageable).map(ProductDto::new);
	}

	@Override
	public Page<ProductDto> searchProductsWithCategory(long categoryId, String searchText, Pageable pageable) {
		return productRepository.searchWithCategory(categoryId, searchText, pageable).map(ProductDto::new);
	}

	@Override
	public Page<ProductDto> getProductsByBrand(long brandId, Pageable pageable) {
		return productRepository.findAllByBrand_Id(brandId, pageable).map(ProductDto::new);
	}

	@Override
	public Page<ProductDto> searchProductsWithBrand(long brandId, String searchText, Pageable pageable) {
		return productRepository.searchWithBrand(brandId, searchText, pageable).map(ProductDto::new);
	}

	@Override
	public void deleteProduct(long id) {
		Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException("Product (ID=" + id + ") not found"));
		productRepository.delete(product);
	}

	@Override
	public ProductDto setProductsPictures(long productId, List<Long> pictureIds) {
		Product product = productRepository.findById(productId).orElseThrow(() -> new ProductNotFoundException("Product (ID=" + productId + ") not found"));

		Set<Picture> newPictures = new HashSet<>();
		for (Long pictureId : pictureIds) {
			newPictures.add(pictureService.getPicture(pictureId));
		}

		product.setPictures(newPictures);
		return new ProductDto(productRepository.save(product));
	}

	@Override
	public int updateStock(long productId, int stock) {
		Product product = productRepository.findById(productId).orElseThrow(() -> new ProductNotFoundException("Product (ID=" + productId + ") not found"));
		product.setStock(product.getStock() + stock);
		productRepository.save(product);
		return product.getStock();
	}
}