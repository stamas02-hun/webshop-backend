package org.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.backend.exception.GlobalExceptionHandler;
import org.backend.exception.InvalidParameterException;
import org.backend.exception.ProductNotFoundException;
import org.backend.model.Brand;
import org.backend.model.Category;
import org.backend.model.Picture;
import org.backend.model.SubCategory;
import org.backend.payload.request.ProductEditRequest;
import org.backend.payload.request.ProductRequest;
import org.backend.payload.response.ProductDto;
import org.backend.service.BrandService;
import org.backend.service.CategoryService;
import org.backend.service.ProductService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.hasItems;

@ExtendWith(MockitoExtension.class)
public class ShopControllerTest {

	private MockMvc mockMvc;

	@Mock
	private ProductService productService;

	@Mock
	private CategoryService categoryService;

	@Mock
	private BrandService brandService;

	@InjectMocks
	private ShopController shopController;

	private static Page<ProductDto> page;

	private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

	@BeforeAll
	static void init() {
		page = Page.empty(PageRequest.of(0, 10));
	}

	@BeforeEach
	void setup() {
		mockMvc = MockMvcBuilders
				.standaloneSetup(shopController)
				.setControllerAdvice(new GlobalExceptionHandler())
				.alwaysDo(print())
				.build();
	}

	@Test
	public void shouldReturnProductPage() throws Exception {
		when(productService.getAllProducts(PageRequest.of(0, 10))).thenReturn(page);

		mockMvc.perform(get("/shop/")
						.param("page", "0")
						.param("size", "10")
				)
				.andExpect(status().isOk())
				.andExpectAll(emptyPageMatchers());

		verify(productService).getAllProducts(PageRequest.of(0, 10));
	}

	@Test
	public void shouldReturnFilteredProductPageBySubCategory() throws Exception {
		when(productService.search(1L, null, null, null, PageRequest.of(0, 10))).thenReturn(page);

		mockMvc.perform(get("/shop/products")
						.param("categoryId", "1")
						.param("page", "0")
						.param("size", "10")
				)
				.andExpect(status().isOk())
				.andExpectAll(emptyPageMatchers());

		verify(productService).search(1L, null, null, null, PageRequest.of(0, 10));
	}

	@Test
	public void shouldReturnFilteredProductPageByBrand() throws Exception {
		when(productService.search(null, 1L, null, null, PageRequest.of(0, 10))).thenReturn(page);

		mockMvc.perform(get("/shop/products")
						.param("brandId", "1")
						.param("page", "0")
						.param("size", "10")
				)
				.andExpect(status().isOk())
				.andExpectAll(emptyPageMatchers());

		verify(productService).search(null, 1L, null, null, PageRequest.of(0, 10));
	}

	@Test
	public void shouldReturnFilteredProductPageBySearch() throws Exception {
		when(productService.search(null, null, "test", null, PageRequest.of(0, 10))).thenReturn(page);

		mockMvc.perform(get("/shop/products")
						.param("search", "test")
						.param("page", "0")
						.param("size", "10"))
				.andExpect(status().isOk())
				.andExpectAll(emptyPageMatchers());

		verify(productService).search(null, null, "test", null, PageRequest.of(0, 10));
	}

	@Test
	public void shouldReturnFilteredProductPageByFeatured() throws Exception {
		when(productService.search(null, null, null, true, PageRequest.of(0, 10))).thenReturn(page);

		mockMvc.perform(get("/shop/products")
						.param("featured", "true")
						.param("page", "0")
						.param("size", "10"))
				.andExpect(status().isOk())
				.andExpectAll(emptyPageMatchers());

		verify(productService).search(null, null, null, true, PageRequest.of(0, 10));
	}

	@Test
	public void shouldReturnFilteredProductPage() throws Exception {
		when(productService.search(1L, 2L, "test", true, PageRequest.of(0, 10))).thenReturn(page);

		mockMvc.perform(get("/shop/products")
						.param("categoryId", "1")
						.param("brandId", "2")
						.param("search", "test")
						.param("featured", "true")
						.param("page", "0")
						.param("size", "10"))
				.andExpect(status().isOk())
				.andExpectAll(emptyPageMatchers());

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
				.andExpect(jsonPath("$.price").value(10))
				.andExpect(jsonPath("$.stock").value(productDto.getStock()))
				.andExpect(jsonPath("$.discount").value(productDto.getDiscount()))
				.andExpect(jsonPath("$.discountedPrice").value(productDto.getDiscountedPrice()))
				.andExpect(jsonPath("$.featured").value(productDto.isFeatured()));

		verify(productService).getProductDtoById(productDto.getId());
	}

	@Test
	public void shouldFailToReturnProductDTOWithoutId() throws Exception {
		mockMvc.perform(get("/shop/product"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(productService);
	}

	@Test
	public void shouldFailToReturnProductDTOWithInvalidId() throws Exception {
		when(productService.getProductDtoById(1L)).thenThrow(new ProductNotFoundException("Product not found!"));

		mockMvc.perform(get("/shop/product").param("id", "1"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$").value("Product not found!"));

		verify(productService).getProductDtoById(1L);
	}

	@Test
	public void shouldReturnCategories() throws Exception {
		Set<SubCategory> subCategories = new HashSet<>();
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
		Picture picture = new Picture(1L, "/test.png", "/test-md.png", "/test-sm.png");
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

	@Test
	public void shouldSaveNewProduct() throws Exception {
		ProductRequest request = new ProductRequest();
		request.setName("test product");
		request.setDescription("test description");
		request.setPrice(BigDecimal.TEN);
		request.setStock(5);
		request.setCategoryId(1L);
		request.setSubCategoryId(2L);
		request.setBrandId(3L);

		ProductDto productDto = new ProductDto();
		productDto.setId(1L);
		productDto.setName(request.getName());
		productDto.setDescription(request.getDescription());
		productDto.setPrice(request.getPrice());
		productDto.setStock(request.getStock());
		productDto.setCategoryId(request.getSubCategoryId());
		productDto.setBrandId(request.getBrandId());

		when(productService.newProduct(any(ProductRequest.class))).thenReturn(productDto);

		mockMvc.perform(post("/shop/new-product")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(request))
				)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value(request.getName()))
				.andExpect(jsonPath("$.description").value(request.getDescription()))
				.andExpect(jsonPath("$.price").value(request.getPrice().doubleValue()))
				.andExpect(jsonPath("$.stock").value(request.getStock()))
				.andExpect(jsonPath("$.categoryId").value(request.getSubCategoryId()))
				.andExpect(jsonPath("$.brandId").value(request.getBrandId()));

		//verify(productService).newProduct(any(ProductRequest.class));
		ArgumentCaptor<ProductRequest> captor = ArgumentCaptor.forClass(ProductRequest.class);

		verify(productService).newProduct(captor.capture());

		ProductRequest captured = captor.getValue();

		assertEquals(request.getName(), captured.getName());
		assertEquals(request.getDescription(), captured.getDescription());
		assertEquals(request.getPrice(), captured.getPrice());
		assertEquals(request.getStock(), captured.getStock());
		assertEquals(request.getCategoryId(), captured.getCategoryId());
		assertEquals(request.getSubCategoryId(), captured.getSubCategoryId());
		assertEquals(request.getBrandId(), captured.getBrandId());
	}

	@Test
	public void shouldEditProduct() throws Exception {
		ProductRequest request = new ProductRequest();
		request.setId(1L);
		request.setName("edited product");
		request.setDescription("edited description");
		request.setPrice(BigDecimal.TWO);

		ProductDto productDto = new ProductDto();
		productDto.setId(1L);
		productDto.setName(request.getName());
		productDto.setDescription(request.getDescription());
		productDto.setPrice(request.getPrice());

		when(productService.editProduct(any(ProductRequest.class))).thenReturn(productDto);

		mockMvc.perform(put("/shop/edit-product")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(request))
				)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value(request.getName()))
				.andExpect(jsonPath("$.description").value(request.getDescription()))
				.andExpect(jsonPath("$.price").value(request.getPrice().doubleValue()));

//		verify(productService).editProduct(any(ProductEditRequest.class));
		ArgumentCaptor<ProductRequest> captor = ArgumentCaptor.forClass(ProductRequest.class);

		verify(productService).editProduct(captor.capture());

		ProductRequest captured = captor.getValue();

		assertEquals(request.getId(), captured.getId());
		assertEquals(request.getName(), captured.getName());
		assertEquals(request.getDescription(), captured.getDescription());
		assertEquals(request.getPrice(), captured.getPrice());
	}

	@Test
	public void shouldSetProductPictures() throws Exception {
		List<Long> pictureIds = List.of(1L, 2L, 3L);

		ProductDto productDto = new ProductDto();
		productDto.setId(1L);
		productDto.setPicturePaths(Set.of("/test1.png", "/test2.png", "/test3.png"));

		when(productService.setProductsPictures(eq(1L), anyList())).thenReturn(productDto);

		mockMvc.perform(post("/shop/set-products-pictures")
						.param("productId", "1")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(pictureIds))
				)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.picturePaths").isArray())
				.andExpect(jsonPath("$.picturePaths.length()").value(pictureIds.size()))
				.andExpect(jsonPath("$.picturePaths", hasItems("/test1.png", "/test2.png", "/test3.png")));

		verify(productService).setProductsPictures(eq(1L), argThat(list -> list.equals(pictureIds)));
	}

	@Test
	public void shouldNotSetProductPicturesIfProductNotFound() throws Exception {
		List<Long> pictureIds = List.of(1L, 2L, 3L);

		when(productService.setProductsPictures(eq(1L), anyList())).thenThrow(new ProductNotFoundException("Product not found!"));

		mockMvc.perform(post("/shop/set-products-pictures")
						.param("productId", "1")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(pictureIds))
				)
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$").value("Product not found!"));

		verify(productService).setProductsPictures(eq(1L), anyList());
	}

	@Test
	public void shouldNotSetProductPicturesIfProductIdIsMissing() throws Exception {
		List<Long> pictureIds = List.of(1L, 2L, 3L);

		mockMvc.perform(post("/shop/set-products-pictures")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(pictureIds))
				)
				.andExpect(status().isBadRequest());

		verifyNoInteractions(productService);
	}

	@Test
	public void shouldNotSetProductPicturesIfProductIdIsEmpty() throws Exception {
		List<Long> pictureIds = List.of(1L, 2L, 3L);

		mockMvc.perform(post("/shop/set-products-pictures")
						.param("productId", "")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(pictureIds))
				)
				.andExpect(status().isBadRequest());

		verifyNoInteractions(productService);
	}

	@Test
	public void shouldNotSetProductPicturesIfPictureIdsAreMissing() throws Exception {
		mockMvc.perform(post("/shop/set-products-pictures")
						.param("productId", "1")
				)
				.andExpect(status().isBadRequest());

		verifyNoInteractions(productService);
	}

	@Test
	public void shouldNotSetProductPicturesIfPictureIdIsEmpty() throws Exception {
		List<Long> pictureIds = List.of();

		when(productService.setProductsPictures(eq(1L), anyList())).thenThrow(new InvalidParameterException("Picture(s) not found!"));

		mockMvc.perform(post("/shop/set-products-pictures")
						.param("productId", "1")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(pictureIds))
				)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$").value("Picture(s) not found!"));

		verify(productService).setProductsPictures(eq(1L), anyList());
	}

	@Test
	public void shouldDeleteProduct() throws Exception {
		ProductDto dto = new ProductDto();
		dto.setId(1L);
		dto.setCategoryId(2L);
		dto.setCategoryName("test category");
		dto.setBrandId(3L);
		dto.setBrandName("test brand");
		dto.setBrandPicturePath("test picture path");
		dto.setName("test name");
		dto.setDescription("test description");
		dto.setPicturePaths(Set.of("test path"));
		dto.setPicturePathsSm(Set.of("test path sm"));
		dto.setPicturePathsMd(Set.of("test path md"));
		dto.setPrice(BigDecimal.TEN);
		dto.setDiscount(10d);
		dto.setDiscountedPrice(BigDecimal.valueOf(9));
		dto.setStock(15);
		dto.setFeatured(false);

		when(productService.deleteProduct(1)).thenReturn(dto);

		mockMvc.perform(delete("/shop/delete-product")
						.param("productId", "1")
				)
				.andExpect(status().isOk())
				.andExpectAll(productDtoMatchers(dto));

		verify(productService).deleteProduct(1);
	}

	@Test
	public void shouldNotDeleteProductIfProductIsNotFound() throws Exception {
		when(productService.deleteProduct(1)).thenThrow(new ProductNotFoundException("Product not found!"));

		mockMvc.perform(delete("/shop/delete-product")
						.param("productId", "1")
				)
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$").value("Product not found!"));

		verify(productService).deleteProduct(1);
	}

	@Test
	public void shouldNotDeleteProductIfProductIdIsEmpty() throws Exception {
		mockMvc.perform(delete("/shop/delete-product"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(productService);
	}

	@Test
	public void shouldAddStock() throws Exception {
		when(productService.updateStock(1, 5)).thenReturn(15);

		mockMvc.perform(post("/shop/add-stock")
						.param("id", "1")
						.param("q", "5")
				)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value("Stock updated for product (ID=1) by 5 successfully!"));

		verify(productService).updateStock(1, 5);
	}

	@Test
	public void shouldNotAddStockIfProductIsNotFound() throws Exception {
		when(productService.updateStock(1, 5)).thenThrow(new ProductNotFoundException("Product not found!"));

		mockMvc.perform(post("/shop/add-stock")
						.param("id", "1")
						.param("q", "5")
				)
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$").value("Product not found!"));

		verify(productService).updateStock(1, 5);
	}

	@Test
	public void shouldNotAddStockIfProductIdIsEmpty() throws Exception {
		mockMvc.perform(post("/shop/add-stock")
						.param("q", "5")
				)
				.andExpect(status().isBadRequest());

		verifyNoInteractions(productService);
	}

	@Test
	public void shouldNotAddStockIfQuantityIsEmpty() throws Exception {
		mockMvc.perform(post("/shop/add-stock")
						.param("id", "1")
				)
				.andExpect(status().isBadRequest());

		verifyNoInteractions(productService);
	}

	@Test
	public void shouldReturnFeaturedProductPage() throws Exception {
		when(productService.getFeaturedProducts(PageRequest.of(0, 10))).thenReturn(page);

		mockMvc.perform(get("/shop/featured")
						.param("page", "0")
						.param("size", "10")
				)
				.andExpect(status().isOk())
				.andExpectAll(emptyPageMatchers());

		verify(productService).getFeaturedProducts(PageRequest.of(0, 10));
	}

	@Test
	public void shouldNotReturnFeaturedProductPageIfPageNumberIsEmpty() throws Exception {
		mockMvc.perform(get("/shop/featured")
						.param("size", "10")
				)
				.andExpect(status().isBadRequest());

		verifyNoInteractions(productService);
	}

	@Test
	public void shouldReturnFeaturedProductList() throws Exception {
		when(productService.getFeaturedProducts(Limit.of(5))).thenReturn(List.of());

		mockMvc.perform(get("/shop/featured-prods")
						.param("limit", "5")
				)
				.andExpect(status().isOk())
				.andExpectAll(jsonPath("$").isArray())
				.andExpect(jsonPath("$").isEmpty());
		verify(productService).getFeaturedProducts(Limit.of(5));
	}

	@Test
	public void shouldNotReturnFeaturedProductListIfLimitIsEmpty() throws Exception {
		mockMvc.perform(get("/shop/featured-prods"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(productService);
	}

	@Test
	public void shouldToggleProductFeaturedState() throws Exception {
		ProductDto productDto = new ProductDto();
		productDto.setId(1);
		productDto.setFeatured(true);

		when(productService.toggleProductFeaturedStatus(1)).thenReturn(productDto);

		mockMvc.perform(put("/shop/toggle-featured")
						.param("productId", "1")
				)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(productDto.getId()))
				.andExpect(jsonPath("$.featured").value(productDto.isFeatured()));

		verify(productService).toggleProductFeaturedStatus(1);
	}

	@Test
	public void shouldNotToggleProductFeaturedStateIfProductIsNotFound() throws Exception {
		when(productService.toggleProductFeaturedStatus(1)).thenThrow(new ProductNotFoundException("Product not found!"));

		mockMvc.perform(put("/shop/toggle-featured")
						.param("productId", "1")
				)
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$").value("Product not found!"));

		verify(productService).toggleProductFeaturedStatus(1);
	}

	@Test
	public void shouldNotToggleProductFeaturedStateIfProductIdIsEmpty() throws Exception {
		mockMvc.perform(put("/shop/toggle-featured"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(productService);
	}

	private ResultMatcher[] emptyPageMatchers() {
		return new ResultMatcher[] {
				status().isOk(),
				jsonPath("$.content").isEmpty()
		};
	}

	private ResultMatcher[] productDtoMatchers(ProductDto dto) {

		return new ResultMatcher[] {
				jsonPath("$.id").value(dto.getId()),
				jsonPath("$.categoryId").value(dto.getCategoryId()),
				jsonPath("$.categoryName").value(dto.getCategoryName()),
				jsonPath("$.brandId").value(dto.getBrandId()),
				jsonPath("$.brandName").value(dto.getBrandName()),
				jsonPath("$.brandPicturePath").value(dto.getBrandPicturePath()),
				jsonPath("$.name").value(dto.getName()),
				jsonPath("$.description").value(dto.getDescription()),
				jsonPath("$.price").value(dto.getPrice()),
				jsonPath("$.discount").value(dto.getDiscount()),
				jsonPath("$.discountedPrice").value(dto.getDiscountedPrice()),
				jsonPath("$.stock").value(dto.getStock()),
				jsonPath("$.featured").value(dto.isFeatured())
		};
	}
}
