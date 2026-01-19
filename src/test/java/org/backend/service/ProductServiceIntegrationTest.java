package org.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.backend.model.*;
import org.backend.payload.request.ProductEditRequest;
import org.backend.payload.request.ProductRequest;
import org.backend.repository.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.*;

import static org.aspectj.runtime.internal.Conversions.intValue;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ProductServiceIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private BrandRepository brandRepository;

	@Autowired
	private CategoryRepository categoryRepository;

	@Autowired
	private SubCategoryRepository subCategoryRepository;

	@Autowired
	private PictureRepository pictureRepository;

	@Autowired
	private ObjectMapper objectMapper;

	private long brandId = 0;

	private long categoryId = 0;

	private long subCategoryId = 0;

	private long pictureId = 0;

	@BeforeAll
	void setup() {
		productRepository.deleteAll();
		subCategoryRepository.deleteAll();
		categoryRepository.deleteAll();
		brandRepository.deleteAll();
		pictureRepository.deleteAll();

		Picture picture = pictureRepository.save(new Picture("test.png"));
		pictureId = picture.getId();

		Brand brand = new Brand();
		brand.setName("Test Brand");
		brand.setPicture(picture);
		brand = brandRepository.save(brand);
		brandId = brand.getId();

		SubCategory subCategory = subCategoryRepository.save(new SubCategory("testsubcategory"));
		subCategoryId = subCategory.getId();

		Set<SubCategory> subCategories = new HashSet<>();
		subCategories.add(subCategory);

		Category category = new Category();
		category.setName("Test Category");
		category.setIcon("Test Icon");
		category.setIconImport("Test Icon Import");
		category.setSubCategories(subCategories);
		category = categoryRepository.save(category);
		categoryId = category.getId();
	}

	@BeforeEach
	void init() {
		productRepository.deleteAll();
	}

	// ---- CREATE ---- //
	@Test
	@WithMockUser(roles = "WORKER")
	public void shouldSaveNewProduct() throws Exception {
		ProductRequest request = newProductRequest();
		mockMvc.perform(post("/shop/new-product").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk()).andExpect(jsonPath("$.name").value("testprod"))
				.andExpect(jsonPath("$.description").value("test description"))
				.andExpect(jsonPath("$.price").value(1660))
				.andExpect(jsonPath("$.brand.id").value(brandId))
				.andExpect(jsonPath("$.category.id").value(subCategoryId))
				.andExpect(jsonPath("$.stock").value(10));
	}

	@Test
	@WithMockUser(roles = "USER")
	public void shouldNotSaveProductWithoutWorkerRole() throws Exception {
		ProductRequest request = newProductRequest();
		mockMvc.perform(post("/shop/new-product").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isForbidden());

		assertTrue(productRepository.findAll().isEmpty(), "Product shouldn't be saved without WORKER role");
	}

	// ---- EDIT ---- //
	@Test
	@WithMockUser(roles = "WORKER")
	public void shouldEditProductData() throws Exception {
		ProductRequest request = newProductRequest();
		mockMvc.perform(post("/shop/new-product").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)));

		ProductEditRequest editRequest = new ProductEditRequest();
		editRequest.setId(productRepository.findAll().getFirst().getId());
		editRequest.setName("new name");
		editRequest.setDescription("new description");
		editRequest.setPrice(BigDecimal.TEN);

		mockMvc.perform(post("/shop/edit-product").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(editRequest)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("new name"))
				.andExpect(jsonPath("$.description").value("new description"))
				.andExpect(jsonPath("$.price").value(10));
	}

	@Test
	@WithMockUser(roles = "WORKER")
	public void shouldEditProductsPictures() throws Exception {
		ProductRequest request = newProductRequest();
		mockMvc.perform(post("/shop/new-product").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)));

		List<Long> pictureIds = new ArrayList<>();
		pictureIds.add(pictureId);

		mockMvc.perform(post("/shop/set-products-pictures?productId=" + productRepository.findAll().getFirst().getId()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(pictureIds)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.pictures[*].id", contains(intValue(pictureId))))
				.andExpect(jsonPath("$.pictures.length()").value(1));
	}

	@Test
	@WithMockUser(roles = "WORKER")
	public void shouldAddStockToProduct() throws Exception {
		ProductRequest request = newProductRequest();
		mockMvc.perform(post("/shop/new-product").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)));
		mockMvc.perform(post("/shop/add-stock?id=" + productRepository.findAll().getFirst().getId() + "&q=10")).andExpect(status().isOk());
		assertEquals(20, productRepository.findAll().getFirst().getStock());
	}

	// ---- DELETE ---- //
	@Test
	@WithMockUser(roles = "WORKER")
	public void shouldDeleteProduct() throws Exception {
		ProductRequest request = newProductRequest();
		mockMvc.perform(post("/shop/new-product").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)));
		mockMvc.perform(delete("/shop/delete-product?productId=" + productRepository.findAll().getFirst().getId())).andExpect(status().isOk());
		assertTrue(productRepository.findAll().isEmpty(), "Product should no longer be stored in the database");
	}

	// ---- PUBLIC ENDPOINTS ---- //
	@Test
	public void shouldReturnProductPage() throws Exception {
		populateDatabaseForPublicEndpointTesting();

		mockMvc.perform(get("/shop/?page=0&size=2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.number").value(0))
				.andExpect(jsonPath("$.size").value(2))
				.andExpect(jsonPath("$.content.length()").value(2));
	}

	@Test
	public void shouldReturnProduct() throws Exception {
		populateDatabaseForPublicEndpointTesting();
		Product product = productRepository.findAll().getFirst();

		mockMvc.perform(get("/shop/product?id=" + product.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(product.getId()))
				.andExpect(jsonPath("$.category.id").value(product.getCategory().getId()))
				.andExpect(jsonPath("$.brand.id").value(product.getBrand().getId()))
				.andExpect(jsonPath("$.name").value(product.getName()))
				.andExpect(jsonPath("$.description").value(product.getDescription()))
				.andExpect(jsonPath("$.pictures[*].id", contains(intValue(product.getPictures().iterator().next().getId()))))
				.andExpect(jsonPath("$.price").value(product.getPrice()))
				/*.andExpect(jsonPath("$.discount").value(product.getDiscount()))*/
				.andExpect(jsonPath("$.stock").value(product.getStock()));
	}

	@Test
	public void shouldReturnCategories() throws Exception {
		populateDatabaseForPublicEndpointTesting();

		mockMvc.perform(get("/shop/get-categories"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.size()").value(1))
				.andExpect(jsonPath("$[0].subCategories.size()").value(2))
				.andExpect(jsonPath("$[0].subCategories[*].name", containsInAnyOrder("testsubcategory", "testsubcategory 2")));
	}

	@Test
	public void shouldReturnBrands() throws Exception {
		populateDatabaseForPublicEndpointTesting();
		mockMvc.perform(get("/shop/get-brands"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.size()").value(2))
				.andExpect(jsonPath("$[*].name", containsInAnyOrder("Test Brand", "Test Brand 2")));
	}

	@Test
	public void shouldReturnProductsMatchingSearchParam() throws Exception {
		populateDatabaseForPublicEndpointTesting();
		//search with multiple matches
		mockMvc.perform(get("/shop/search?search=test&page=0&size=10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.number").value(0))
				.andExpect(jsonPath("$.size").value(10))
				.andExpect(jsonPath("$.content.length()").value(4));

		//search with a single match
		mockMvc.perform(get("/shop/search?search=4&page=0&size=10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.number").value(0))
				.andExpect(jsonPath("$.size").value(10))
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].name").value("Test Product 4"));

		//search with no matches
		mockMvc.perform(get("/shop/search?search=asd&page=0&size=10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.number").value(0))
				.andExpect(jsonPath("$.size").value(10))
				.andExpect(jsonPath("$.content.length()").value(0));
	}

	@Test
	public void shouldReturnProductsWithinSubCategory() throws Exception {
		populateDatabaseForPublicEndpointTesting();
		mockMvc.perform(get("/shop/get-products-by-category?categoryId=" + subCategoryId + "&page=0&size=10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.number").value(0))
				.andExpect(jsonPath("$.size").value(10))
				.andExpect(jsonPath("$.content.length()").value(3));
	}

	@Test
	public void shouldReturnProductsMatchingSearchParamWithinSubCategory() throws Exception {
		populateDatabaseForPublicEndpointTesting();

		//search with multiple matches
		mockMvc.perform(get("/shop/search-products-with-category?categoryId=" + subCategoryId + "&search=test&page=0&size=10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.number").value(0))
				.andExpect(jsonPath("$.size").value(10))
				.andExpect(jsonPath("$.content.length()").value(3));

		//search with 1 match
		mockMvc.perform(get("/shop/search-products-with-category?categoryId=" + subCategoryId + "&search=3&page=0&size=10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.number").value(0))
				.andExpect(jsonPath("$.size").value(10))
				.andExpect(jsonPath("$.content.length()").value(1));

		//search with no matches
		mockMvc.perform(get("/shop/search-products-with-category?categoryId=" + subCategoryId + "&search=asd&page=0&size=10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.number").value(0))
				.andExpect(jsonPath("$.size").value(10))
				.andExpect(jsonPath("$.content.length()").value(0));
	}

	@Test
	public void shouldReturnProductsWithinBrand() throws Exception {
		populateDatabaseForPublicEndpointTesting();

		mockMvc.perform(get("/shop/get-products-by-brand?brandId=" + brandId + "&page=0&size=10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.number").value(0))
				.andExpect(jsonPath("$.size").value(10))
				.andExpect(jsonPath("$.content.length()").value(2));
	}

	@Test
	public void shouldReturnProductsMatchingSearchParamWithinBrand() throws Exception {
		populateDatabaseForPublicEndpointTesting();

		//search with multiple matches
		mockMvc.perform(get("/shop/search-products-with-brand?brandId=" + brandId + "&search=test&page=0&size=10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.number").value(0))
				.andExpect(jsonPath("$.size").value(10))
				.andExpect(jsonPath("$.content.length()").value(2));

		//search with 1 match
		mockMvc.perform(get("/shop/search-products-with-brand?brandId=" + brandId + "&search=test product 2&page=0&size=10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.number").value(0))
				.andExpect(jsonPath("$.size").value(10))
				.andExpect(jsonPath("$.content.length()").value(1));

		//search with no matches
		mockMvc.perform(get("/shop/search-products-with-brand?brandId=" + brandId + "&search=asd&page=0&size=10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.number").value(0))
				.andExpect(jsonPath("$.size").value(10))
				.andExpect(jsonPath("$.content.length()").value(0));
	}

	private ProductRequest newProductRequest() {
		ProductRequest request = new ProductRequest();
		request.setName("testprod");
		request.setDescription("test description");
		request.setPrice(BigDecimal.valueOf(1660));
		request.setBrandId(brandId);
		request.setCategoryId(categoryId);
		request.setSubCategoryId(subCategoryId);
		request.setStock(10);
		return request;
	}

	private void populateDatabaseForPublicEndpointTesting() throws NoSuchElementException {
		Picture picture = new Picture("testprod.png");
		pictureRepository.save(picture);

		Set<SubCategory> subCategories = new HashSet<>();
		SubCategory subCategory = categoryRepository.findAll().getFirst().getSubCategories().stream().findFirst().orElseThrow();
		SubCategory secondSubCategory = new SubCategory("testsubcategory 2");
		secondSubCategory = subCategoryRepository.save(secondSubCategory);
		subCategories.add(subCategory);
		subCategories.add(secondSubCategory);
		subCategoryId = subCategory.getId();

		Category category = categoryRepository.findAll().getFirst();
		category.setSubCategories(subCategories);
		categoryRepository.save(category);

		Brand brand = brandRepository.findById(brandId).orElseThrow();
		Brand secondBrand = new Brand();
		secondBrand.setName("Test Brand 2");
		secondBrand.setPicture(picture);
		secondBrand = brandRepository.save(secondBrand);

		Product product = new Product();
		product.setName("Test Product");
		product.setDescription("test description");
		product.setPrice(BigDecimal.valueOf(1660));
		product.setBrand(brand);
		product.setCategory(subCategory);
		product.setStock(10);
		product.setPictures(Set.of(picture));
		productRepository.save(product);

		product = new Product();
		product.setName("Test Product 2");
		product.setDescription("test description");
		product.setPrice(BigDecimal.valueOf(1660));
		product.setBrand(brand);
		product.setCategory(subCategory);
		product.setStock(10);
		product.setPictures(Set.of(picture));
		productRepository.save(product);

		product = new Product();
		product.setName("Test Product 3");
		product.setDescription("test description");
		product.setPrice(BigDecimal.valueOf(1660));
		product.setBrand(secondBrand);
		product.setCategory(subCategory);
		product.setStock(10);
		product.setPictures(Set.of(picture));
		productRepository.save(product);

		product = new Product();
		product.setName("Test Product 4");
		product.setDescription("test description");
		product.setPrice(BigDecimal.valueOf(1660));
		product.setBrand(secondBrand);
		product.setCategory(secondSubCategory);
		product.setStock(10);
		product.setPictures(Set.of(picture));
		productRepository.save(product);
	}
}