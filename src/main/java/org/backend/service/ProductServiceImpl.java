package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.exception.InvalidParameterException;
import org.backend.exception.ProductNotFoundException;
import org.backend.model.*;
import org.backend.payload.request.ProductEditRequest;
import org.backend.payload.request.ProductRequest;
import org.backend.payload.response.ProductDto;
import org.backend.repository.ProductRepository;
import org.backend.service.dto.ProductDiscountContext;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
	private final ProductRepository productRepository;
	private final SubCategoryServiceImpl subCategoryService;
	private final BrandServiceImpl brandService;
	private final PictureServiceImpl pictureService;
	private final DiscountService discountService;

	@Override
	public Page<ProductDto> getAllProducts(Pageable pageable) {
		//Page<ProductDto> page = productRepository.findAll(pageable).map(ProductDto::new);
		Page<ProductDto> page = productRepository.findAllByListedTrue(pageable).map(ProductDto::new);
		return setDiscount(page);
	}

    @Override
    public List<ProductDto> getProductList() {
        List<ProductDto> products = productRepository.findAll().stream().map(ProductDto::new).toList();
        return setDiscount(products);
    }

	@Override
	public Product getProductById(Long id) {
		return productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException("Product with id: " + id + " not found in DB"));
	}

	@Override
	public ProductDto getProductDtoById(long id) {
		ProductDto productDto = new ProductDto(productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException("Product (ID=" + id + ") not found")));
		return setDiscount(productDto);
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
	public Page<ProductDto> search(Long categoryId, Long brandId, String search, Boolean featured, Pageable pageable) {
		Page<ProductDto> page = productRepository.search(categoryId, brandId, search, featured, pageable).map(ProductDto::new);
		return setDiscount(page);
	}

	@Override
	public String deleteProduct(long id) {
		Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException("Product (ID=" + id + ") not found"));
		product.setListed(false);
		product.setFeatured(false);
		productRepository.save(product);
		return String.format("Product '%s %s' deleted successfully!", product.getBrand().getName(), product.getName());
	}

	@Override
	public ProductDto setProductsPictures(long productId, List<Long> pictureIds) {
		Product product = productRepository.findById(productId).orElseThrow(() -> new ProductNotFoundException("Product (ID=" + productId + ") not found"));
		if (pictureIds.isEmpty()) throw new InvalidParameterException("No pictures uploaded!");

		Set<Picture> newPictures = new HashSet<>();
		for (Long pictureId : pictureIds) {
			newPictures.add(pictureService.getPicture(pictureId));
		}

		product.setPictures(newPictures);
		return setDiscount(new ProductDto(productRepository.save(product)));
	}

	@Override
	public int updateStock(long productId, int stock) {
		Product product = productRepository.findById(productId).orElseThrow(() -> new ProductNotFoundException("Product (ID=" + productId + ") not found"));
		product.setStock(product.getStock() + stock);
		productRepository.save(product);
		return product.getStock();
	}

	@Override
	public Page<ProductDto> getFeaturedProducts(Pageable pageable) {
		return productRepository.getProductsByFeaturedTrue(pageable).map(ProductDto::new);
	}

	@Override
	public List<ProductDto> getFeaturedProducts(Limit limit) {
		List<ProductDto> products = productRepository.getAllByFeaturedTrue(limit).stream().map(ProductDto::new).toList();
		return  setDiscount(products);
	}

	@Override
	public ProductDto toggleProductFeaturedStatus(long productId) {
		Product product = productRepository.findById(productId).orElseThrow(() -> new ProductNotFoundException("Product (ID=" + productId + ") not found"));
		product.setFeatured(!product.isFeatured());
		return new ProductDto(productRepository.save(product));
	}

	private ProductDto setDiscount(ProductDto productDto) {
		Discount discount = discountService.getDiscount(productDto.getId(), productDto.getCategoryId());
		if (discount != null) {
			productDto.setDiscount(discount.getValue());
			productDto.setDiscountedPrice(productDto.getPrice().multiply(BigDecimal.valueOf((100 - productDto.getDiscount()) / 100)));
		}

		return productDto;
	}

	private Page<ProductDto> setDiscount(Page<ProductDto> page) {
		List<ProductDiscountContext> products = page.getContent().stream().map(product -> new ProductDiscountContext(product.getId(), product.getCategoryId())).toList();
		Map<Long, Discount> discounts = discountService.getDiscountsForProducts(products);

		for (ProductDto dto : page.getContent()) {
			Discount discount = discounts.get(dto.getId());
			if (discount != null) {
				dto.setDiscount(discount.getValue());
				dto.setDiscountedPrice(dto.getPrice().multiply(BigDecimal.valueOf((100 - dto.getDiscount()) / 100)));
			}
		}

		return page;
	}

	private List<ProductDto> setDiscount(List<ProductDto> products) {
		List<ProductDiscountContext> productDiscountContexts = products.stream().map(product -> new ProductDiscountContext(product.getId(), product.getCategoryId())).toList();
		Map<Long, Discount> discounts = discountService.getDiscountsForProducts(productDiscountContexts);

		for (ProductDto dto : products) {
			Discount discount = discounts.get(dto.getId());
			if (discount != null) {
				dto.setDiscount(discount.getValue());
				dto.setDiscountedPrice(dto.getPrice().multiply(BigDecimal.valueOf((100 - dto.getDiscount()) / 100)));
			}
		}

		return products;
	}
}