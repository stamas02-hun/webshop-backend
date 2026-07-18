package org.backend.controller;

import lombok.RequiredArgsConstructor;
import org.backend.model.Brand;
import org.backend.model.Category;
import org.backend.payload.request.ProductEditRequest;
import org.backend.payload.request.ProductRequest;
import org.backend.payload.response.ProductDto;
import org.backend.service.BrandService;
import org.backend.service.CategoryService;
import org.backend.service.ProductService;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shop")
@RequiredArgsConstructor
public class ShopController {

	private final ProductService productService;
	private final CategoryService categoryService;
	private final BrandService brandService;

    @GetMapping("/all")
    public ResponseEntity<List<ProductDto>> getAllProducts() {
        return ResponseEntity.ok(productService.getProductList());
    }

	@GetMapping("/")
	public ResponseEntity<Page<ProductDto>> getAllProducts(@RequestParam int page, @RequestParam int size) {
		return ResponseEntity.ok(productService.getAllProducts(PageRequest.of(page, size)));
	}

	@GetMapping("/products")
	public ResponseEntity<Page<ProductDto>> searchProducts(@RequestParam(required = false) Long categoryId, @RequestParam(required = false) Long brandId, @RequestParam(required = false) String search, @RequestParam(required = false) Boolean featured, @RequestParam int page, @RequestParam int size) {
		return ResponseEntity.ok(productService.search(categoryId, brandId, search, featured, PageRequest.of(page, size)));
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

	@PostMapping("/new-product")
	@PreAuthorize("hasRole('ROLE_WORKER')")
	public ResponseEntity<ProductDto> createNewProduct(@RequestBody ProductRequest productRequest) {
		return ResponseEntity.ok(productService.newProduct(productRequest));
	}

	@PutMapping("/edit-product")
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
		return ResponseEntity.ok(productService.deleteProduct(productId));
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
