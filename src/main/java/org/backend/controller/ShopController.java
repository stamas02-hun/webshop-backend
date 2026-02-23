package org.backend.controller;

import lombok.RequiredArgsConstructor;
import org.backend.model.Brand;
import org.backend.model.Category;
import org.backend.payload.request.ProductEditRequest;
import org.backend.payload.request.ProductRequest;
import org.backend.payload.response.ProductDto;
import org.backend.payload.response.Response;
import org.backend.service.BrandService;
import org.backend.service.CategoryService;
import org.backend.service.ProductService;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shop")
@RequiredArgsConstructor
public class ShopController {

	private final ProductService productService;
	private final CategoryService categoryService;
	private final BrandService brandService;

	@GetMapping("/")
	public ResponseEntity<Page<ProductDto>> getAllProducts(@RequestParam int page, @RequestParam int size) {
		return ResponseEntity.ok(productService.getAllProducts(PageRequest.of(page, size)));
	}

	@GetMapping("/product")
	public ResponseEntity<ProductDto> getProductById(@RequestParam long id) {
		return ResponseEntity.ok(productService.getProductDtoById(id));
	}

	@GetMapping("/get-categories")
	public ResponseEntity<List<Category>> getAllCategories() {
		return ResponseEntity.ok(categoryService.getAllCategories());
	}

	@GetMapping("/get-brands")
	public ResponseEntity<List<Brand>> getAllBrands() {
		return ResponseEntity.ok(brandService.findAll());
	}

	@GetMapping("/search")
	public ResponseEntity<Page<ProductDto>> getProductsBySearch(@RequestParam String search, @RequestParam int page, @RequestParam int size) {
		return ResponseEntity.ok(productService.searchProducts(search, PageRequest.of(page, size)));
	}

	@GetMapping("/get-products-by-category")
	public ResponseEntity<Page<ProductDto>> getProductsByCategory(@RequestParam long categoryId, @RequestParam int page, @RequestParam int size) {
		return ResponseEntity.ok(productService.getProductsBySubCategory(categoryId, PageRequest.of(page, size)));
	}

	@GetMapping("/search-products-with-category")
	public ResponseEntity<Page<ProductDto>> searchProductsWithCategory(@RequestParam long categoryId, @RequestParam String search, @RequestParam int page, @RequestParam int size) {
		return ResponseEntity.ok(productService.searchProductsWithCategory(categoryId, search, PageRequest.of(page, size)));
	}

	@GetMapping("/get-products-by-brand")
	public ResponseEntity<Page<ProductDto>> getProductsByBrand(@RequestParam long brandId, @RequestParam int page, @RequestParam int size) {
		return ResponseEntity.ok(productService.getProductsByBrand(brandId, PageRequest.of(page, size)));
	}

	@GetMapping("/search-products-with-brand")
	public ResponseEntity<Page<ProductDto>> searchProductsWithBrand(@RequestParam long brandId, @RequestParam String search, @RequestParam int page, @RequestParam int size) {
		return ResponseEntity.ok(productService.searchProductsWithBrand(brandId, search, PageRequest.of(page, size)));
	}

	@PostMapping("/new-product")
	@PreAuthorize("hasRole('ROLE_WORKER')")
	public ResponseEntity<ProductDto> createNewProduct(@RequestBody ProductRequest productRequest) {
		return ResponseEntity.ok(productService.newProduct(productRequest));
	}

	@PostMapping("/edit-product")
	@PreAuthorize("hasRole('ROLE_WORKER')")
	public ResponseEntity<ProductDto> editProduct(@RequestBody ProductEditRequest productEditRequest) {
		return ResponseEntity.ok(productService.editProduct(productEditRequest));
	}

	@PostMapping("/set-products-pictures")
	@PreAuthorize("hasRole('ROLE_WORKER')")
	public ResponseEntity<ProductDto> setProductPictures(@RequestParam long productId, @RequestBody List<Long> pictureIds) {
		return ResponseEntity.ok(productService.setProductsPictures(productId, pictureIds));
	}

	@DeleteMapping("/delete-product")
	@PreAuthorize("hasRole('ROLE_WORKER')")
	public ResponseEntity<String> deleteProduct(@RequestParam long productId) {
		productService.deleteProduct(productId);
		return ResponseEntity.ok("Product (ID=" + productId + ") deleted successfully");
	}

	@PostMapping("/add-stock")
	@PreAuthorize("hasRole('ROLE_WORKER')")
	public ResponseEntity<String> addStock(@RequestParam("id") long productId, @RequestParam("q") int quantity) {
		productService.updateStock(productId, quantity);
		return ResponseEntity.ok(String.format("Stock updated for product (ID=%d) by %d successfully!", productId, quantity));
	}

	@GetMapping("/featured")
	public ResponseEntity<Page<ProductDto>> getFeaturedProducts(@RequestParam int page, @RequestParam(required = false, defaultValue = "10") int size) {
		return ResponseEntity.ok(productService.getFeaturedProducts(PageRequest.of(page, size)));
	}

	@GetMapping("/featured-prods")
	public ResponseEntity<List<ProductDto>> getFeaturedProds(@RequestParam int limit) {
		return ResponseEntity.ok(productService.getFeaturedProducts(Limit.of(limit)));
	}

	@PutMapping("/toggle-featured")
	@PreAuthorize("hasRole('ROLE_WORKER')")
	public ResponseEntity<ProductDto> toggleFeaturedStatus(@RequestParam long productId) {
		return ResponseEntity.ok(productService.toggleProductFeaturedStatus(productId));
	}
}
