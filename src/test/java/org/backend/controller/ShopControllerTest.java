package org.backend.controller;

import org.backend.model.Brand;
import org.backend.model.Category;
import org.backend.model.Picture;
import org.backend.model.SubCategory;
import org.backend.payload.response.ProductDto;
import org.backend.service.BrandService;
import org.backend.service.CategoryService;
import org.backend.service.ProductService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ShopController.class)
@AutoConfigureMockMvc(addFilters = false, printOnlyOnFailure = false)
public class ShopControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ProductService productService;

	@Autowired
	private CategoryService categoryService;

	@Autowired
	private BrandService brandService;

	@TestConfiguration
	static class ShopControllerTestContext {

		@Bean
		public ProductService productService() {
			return Mockito.mock(ProductService.class);
		}

		@Bean
		public CategoryService categoryService() {
			return Mockito.mock(CategoryService.class);
		}

		@Bean
		public BrandService brandService() {
			return Mockito.mock(BrandService.class);
		}
	}

	private static Page<ProductDto> page;

	@BeforeAll
	static void init() {
		page = Page.empty(PageRequest.of(0, 10));
	}

	@Test
	public void shouldReturnProductPage() throws Exception {
		when(productService.getAllProducts(PageRequest.of(0, 10))).thenReturn(page);

		mockMvc.perform(get("/shop/")
				.param("page", "0")
				.param("size", "10")
		)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray())
				.andExpect(jsonPath("$.content").isEmpty())
				.andExpect(jsonPath("$.empty").value(true))
				.andExpect(jsonPath("$.size").value(10));

		verify(productService).getAllProducts(PageRequest.of(0, 10));
	}

	@Test
	public void shouldReturnFilteredProductPage() throws Exception {
		when(productService.search(1L, null, null, null, PageRequest.of(0, 10))).thenReturn(page);
		when(productService.search(1L, 2L, null, null, PageRequest.of(0, 10))).thenReturn(page);
		when(productService.search(1L, 2L, "test", null, PageRequest.of(0, 10))).thenReturn(page);
		when(productService.search(1L, 2L, "test", true, PageRequest.of(0, 10))).thenReturn(page);

		mockMvc.perform(get("/shop/products")
						.param("categoryId", "1")
						.param("page", "0")
						.param("size", "10")
				)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray())
				.andExpect(jsonPath("$.content").isEmpty())
				.andExpect(jsonPath("$.empty").value(true))
				.andExpect(jsonPath("$.size").value(10));

		verify(productService).search(1L, null, null, null, PageRequest.of(0, 10));

		mockMvc.perform(get("/shop/products")
						.param("categoryId", "1")
						.param("brandId", "2")
						.param("page", "0")
						.param("size", "10")
				)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray())
				.andExpect(jsonPath("$.content").isEmpty())
				.andExpect(jsonPath("$.empty").value(true))
				.andExpect(jsonPath("$.size").value(10));

		verify(productService).search(1L, 2L, null, null, PageRequest.of(0, 10));

		mockMvc.perform(get("/shop/products")
						.param("categoryId", "1")
						.param("brandId", "2")
						.param("search", "test")
						.param("page", "0")
						.param("size", "10")
				)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray())
				.andExpect(jsonPath("$.content").isEmpty())
				.andExpect(jsonPath("$.empty").value(true))
				.andExpect(jsonPath("$.size").value(10));

		verify(productService).search(1L, 2L, "test", null, PageRequest.of(0, 10));

		mockMvc.perform(get("/shop/products")
						.param("categoryId", "1")
						.param("brandId", "2")
						.param("search", "test")
						.param("featured", "true")
						.param("page", "0")
						.param("size", "10")
				)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray())
				.andExpect(jsonPath("$.content").isEmpty())
				.andExpect(jsonPath("$.empty").value(true))
				.andExpect(jsonPath("$.size").value(10));

		verify(productService).search(1L, 2L, "test", true, PageRequest.of(0, 10));
	}

	@Test
	public void shouldReturnProductDTO() throws Exception {
		ProductDto productDto = new ProductDto();
		productDto.setId(1L);
		productDto.setCategoryId(2L);
		productDto.setCategoryName("test category");
		productDto.setBrandId(3L);
		productDto.setBrandName("test brand");
		productDto.setBrandPicturePath("/test.png");
		productDto.setName("test product");
		productDto.setDescription("test description");
		productDto.setPicturePaths(Set.of("/test.png"));
		productDto.setPrice(BigDecimal.TEN);
		productDto.setStock(15);
		productDto.setFeatured(true);

		when(productService.getProductDtoById(productDto.getId())).thenReturn(productDto);

		mockMvc.perform(get("/shop/product").param("id", String.valueOf(productDto.getId())))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(productDto.getId()))
				.andExpect(jsonPath("$.categoryId").value(productDto.getCategoryId()))
				.andExpect(jsonPath("$.categoryName").value(productDto.getCategoryName()))
				.andExpect(jsonPath("$.brandId").value(productDto.getBrandId()))
				.andExpect(jsonPath("$.brandName").value(productDto.getBrandName()))
				.andExpect(jsonPath("$.brandPicturePath").value(productDto.getBrandPicturePath()))
				.andExpect(jsonPath("$.name").value(productDto.getName()))
				.andExpect(jsonPath("$.description").value(productDto.getDescription()))
				.andExpect(jsonPath("$.picturePaths").isArray())
				.andExpect(jsonPath("$.picturePaths").isNotEmpty())
				.andExpect(jsonPath("$.picturePaths[0]").value(productDto.getPicturePaths().toArray()[0]))
				.andExpect(jsonPath("$.price").value(productDto.getPrice().doubleValue()))
				.andExpect(jsonPath("$.stock").value(productDto.getStock()))
				.andExpect(jsonPath("$.discount").value(productDto.getDiscount()))
				.andExpect(jsonPath("$.discountedPrice").value(productDto.getDiscountedPrice()))
				.andExpect(jsonPath("$.featured").value(productDto.isFeatured()));

		verify(productService).getProductDtoById(productDto.getId());
	}

	@Test
	public void shouldReturnCategories() throws Exception {
		Set<SubCategory> subCategories = new HashSet<SubCategory>();
		subCategories.add(new SubCategory(1L, "subcategory"));
		List<Category> categories = List.of(new Category(1L, "category", "icon", "iconimp", subCategories));

		when(categoryService.getAllCategories()).thenReturn(categories);

		mockMvc.perform(get("/shop/get-categories"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$.length()").value(categories.size()))
				.andExpect(jsonPath("$[0].id").value(categories.getFirst().getId()))
				.andExpect(jsonPath("$[0].name").value(categories.getFirst().getName()))
				.andExpect(jsonPath("$[0].icon").value(categories.getFirst().getIcon()))
				.andExpect(jsonPath("$[0].iconImport").value(categories.getFirst().getIconImport()))
				.andExpect(jsonPath("$[0].subCategories").isArray())
				.andExpect(jsonPath("$[0].subCategories.length()").value(categories.getFirst().getSubCategories().size()))
				.andExpect(jsonPath("$[0].subCategories[0].id").value(((SubCategory) categories.getFirst().getSubCategories().toArray()[0]).getId()))
				.andExpect(jsonPath("$[0].subCategories[0].name").value(((SubCategory) categories.getFirst().getSubCategories().toArray()[0]).getName()));

		verify(categoryService).getAllCategories();
	}

	@Test
	public void shouldReturnBrands() throws Exception {
		Picture picture = new Picture(1L, "/test.png");
		List<Brand> brands = List.of(new Brand(2L, "brand", picture));
		when(brandService.findAll()).thenReturn(brands);

		mockMvc.perform(get("/shop/get-brands"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$.length()").value(brands.size()))
				.andExpect(jsonPath("$[0].id").value(brands.getFirst().getId()))
				.andExpect(jsonPath("$[0].name").value(brands.getFirst().getName()))
				.andExpect(jsonPath("$[0].picture.id").value(brands.getFirst().getPicture().getId()))
				.andExpect(jsonPath("$[0].picture.path").value(brands.getFirst().getPicture().getPath()));

		verify(brandService).findAll();
	}

	/*
	* POST /shop/new-product
	* PUT /shop/edit-product
	* POST /shop/set-product-pictures
	* DELETE /shop/delete-product
	* POST /shop/add-stock
	* GET /shop/featured
	* GET /shop/featured-prods
	* PUT /shop/toggle-featured
	* */
}
