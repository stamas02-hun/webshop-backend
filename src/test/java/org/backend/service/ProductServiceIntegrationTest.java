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
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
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
	private UserRepository userRepository;

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private ObjectMapper objectMapper;

	private Picture picture;
	private Brand brand = new Brand();
	private Category category = new Category();
	private SubCategory subCategory;
	private User testUser;
	private User testWorker;

	@BeforeAll
	void setup() {
		// delete all products, brands, (sub)categories and pictures from FlyWayDB migration scripts
		productRepository.deleteAll();
		brandRepository.deleteAll();
		subCategoryRepository.deleteAll();
		categoryRepository.deleteAll();
		pictureRepository.deleteAll();

		// initialize test brand, (sub)category and picture for testing
		picture = pictureRepository.save(new Picture("test.png"));

		brand.setName("Test brand");
		brand.setPicture(picture);
		brand = brandRepository.save(brand);

		subCategory = subCategoryRepository.save(new SubCategory("test sub category"));

		Set<SubCategory> subCategories = new HashSet<>();
		subCategories.add(subCategory);

		category.setName("test category");
		category.setIcon("test icon");
		category.setIconImport("test icon import");
		category.setSubCategories(subCategories);
		category = categoryRepository.save(category);

		// initialize worker & user role accounts for testing
		Role userRole = roleRepository.findByRole(ERole.ROLE_USER).orElseThrow();
		Role workerRole = roleRepository.findByRole(ERole.ROLE_WORKER).orElseThrow();

		testUser = new User();
		testUser.setUsername("testUser");
		testUser.setPassword("123456");
		testUser.setEmail("testuser@mail.com");
		testUser.setRoles(Set.of(userRole));
		testUser = userRepository.save(testUser);

		testWorker = new User();
		testWorker.setUsername("testWorker");
		testWorker.setPassword("123456");
		testWorker.setEmail("testworker@mail.com");
		testWorker.setRoles(Set.of(workerRole));
		testWorker = userRepository.save(testWorker);
	}

	@BeforeEach
	void init() {
		productRepository.deleteAll();
	}

	@Test
	@WithUserDetails(value = "testWorker")
	public void shouldSaveNewProduct() throws Exception {
		ProductRequest request = getTestProductRequest();
		mockMvc.perform(post("/shop/new-product").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value(request.getName()))
				.andExpect(jsonPath("$.description").value(request.getDescription()))
				.andExpect(jsonPath("$.price").value(request.getPrice()))
				.andExpect(jsonPath("$.categoryId").value(request.getSubCategoryId()))
				.andExpect(jsonPath("$.categoryName").value(subCategory.getName()))
				.andExpect(jsonPath("$.brandId").value(request.getBrandId()))
				.andExpect(jsonPath("$.brandName").value(brand.getName()))
				.andExpect(jsonPath("$.brandPicturePath").value(brand.getPicture().getPath()));
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldNotSaveProductWithoutWorkerRole() throws Exception {
		ProductRequest request = getTestProductRequest();
		mockMvc.perform(post("/shop/new-product").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithUserDetails(value = "testWorker")
	public void shouldSetProductsPicture() throws Exception {
		Product product = saveTestProduct();
		mockMvc.perform(post("/shop/set-products-pictures?productId=" + product.getId()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(List.of(picture.getId()))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("test product"))
				.andExpect(jsonPath("$.description").value("test description"))
				.andExpect(jsonPath("$.price").value(10.0))
				.andExpect(jsonPath("$.categoryId").value(subCategory.getId()))
				.andExpect(jsonPath("$.categoryName").value(subCategory.getName()))
				.andExpect(jsonPath("$.brandId").value(brand.getId()))
				.andExpect(jsonPath("$.brandName").value(brand.getName()))
				.andExpect(jsonPath("$.brandPicturePath").value(brand.getPicture().getPath()))
				.andExpect(jsonPath("$.picturePaths.size()").value(1))
				.andExpect(jsonPath("$.picturePaths[0]").value(picture.getPath()));
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldNotSetProductsPictureWithoutWorkerRole() throws Exception {
		Product product = saveTestProduct();
		mockMvc.perform(post("/shop/set-products-pictures?productId=" + product.getId()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(List.of(picture.getId()))))
				.andExpect(status().isForbidden());
	}

	@Test
	public void shouldGetProductPage() throws Exception {
		saveTestProduct();
		saveTestProduct();

		mockMvc.perform(get("/shop/?page=0&size=10"))
				.andExpect(jsonPath("$.totalElements").value(2));
	}

	@Test
	public void shouldGetProductDetails() throws Exception {
		Product product = saveTestProduct();

		mockMvc.perform(get("/shop/product?id=" + product.getId()))
				.andExpect(jsonPath("$.id").value(product.getId()))
				.andExpect(jsonPath("$.name").value(product.getName()))
				.andExpect(jsonPath("$.description").value(product.getDescription()))
				.andExpect(jsonPath("$.price").value(10.0))
				.andExpect(jsonPath("$.categoryId").value(subCategory.getId()))
				.andExpect(jsonPath("$.categoryName").value(subCategory.getName()))
				.andExpect(jsonPath("$.brandId").value(brand.getId()))
				.andExpect(jsonPath("$.brandName").value(brand.getName()))
				.andExpect(jsonPath("$.brandPicturePath").value(brand.getPicture().getPath()))
				.andExpect(jsonPath("$.picturePaths.size()").value(0))
				.andExpect(jsonPath("$.stock").value(product.getStock()))
				.andExpect(jsonPath("$.featured").value(false));
	}

	@Test
	@WithUserDetails(value = "testWorker")
	public void shouldUpdateProductStock() throws Exception {
		Product product = saveTestProduct();

		mockMvc.perform(post("/shop/add-stock?id=" + product.getId() + "&q=5"))
				.andExpect(status().isOk());

		Product updatedProduct = productRepository.findById(product.getId()).orElseThrow();

		assertEquals(product.getStock() + 5, updatedProduct.getStock());
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldNotUpdateProductStockWithoutWorkerRole() throws Exception {
		Product product = saveTestProduct();

		mockMvc.perform(post("/shop/add-stock?id=" + product.getId() + "&q=5"))
				.andExpect(status().isForbidden());

		Product updatedProduct = productRepository.findById(product.getId()).orElseThrow();

		assertEquals(product.getStock(), updatedProduct.getStock());
	}

	@Test
	@WithUserDetails(value = "testWorker")
	public void shouldEditProductDetails() throws Exception {
		Product product = saveTestProduct();
		ProductEditRequest request = getTestProductEditRequest(product.getId());

		mockMvc.perform(put("/shop/edit-product").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value(request.getName()))
				.andExpect(jsonPath("$.description").value(request.getDescription()))
				.andExpect(jsonPath("$.price").value(request.getPrice()));
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldNotEditProductDetailsWithoutWorkerRole() throws Exception {
		Product product = saveTestProduct();
		ProductEditRequest request = getTestProductEditRequest(product.getId());

		mockMvc.perform(put("/shop/edit-product").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isForbidden());

		Product updatedProduct = productRepository.findById(product.getId()).orElseThrow();

		assertEquals(product.getName(), updatedProduct.getName());
		assertEquals(product.getDescription(), updatedProduct.getDescription());
		assertEquals(0, updatedProduct.getPrice().compareTo(product.getPrice()));
	}

	@Test
	@WithUserDetails(value = "testWorker")
	public void shouldToggleProductFeaturedState() throws Exception {
		Product product = saveTestProduct();

		mockMvc.perform(put("/shop/toggle-featured?productId=" + product.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.featured").value(true));

		mockMvc.perform(put("/shop/toggle-featured?productId=" + product.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.featured").value(false));
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldNotToggleProductFeaturedStateWithoutWorkerRole() throws Exception {
		Product product = saveTestProduct();

		mockMvc.perform(put("/shop/toggle-featured?productId=" + product.getId()))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithUserDetails(value = "testWorker")
	public void shouldDeleteProduct() throws Exception {
		Product product = saveTestProduct();

		mockMvc.perform(put("/shop/toggle-featured?productId=" + product.getId()));

		mockMvc.perform(delete("/shop/delete-product?productId=" + product.getId()))
				.andExpect(status().isOk());

		Product updatedProduct = productRepository.findById(product.getId()).orElseThrow();

		assertFalse(updatedProduct.isListed());
		assertFalse(updatedProduct.isFeatured());
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldNotDeleteProductWithoutWorkerRole() throws Exception {
		Product product = saveTestProduct();

		mockMvc.perform(delete("/shop/delete-product?productId=" + product.getId()))
				.andExpect(status().isForbidden());
	}

	/* Search product test */

	private ProductRequest getTestProductRequest() {
		ProductRequest request = new ProductRequest();
		request.setName("test product");
		request.setDescription("test description");
		request.setPrice(BigDecimal.TEN);
		request.setBrandId(brand.getId());
		request.setCategoryId(category.getId());
		request.setSubCategoryId(subCategory.getId());
		request.setStock(10);
		return request;
	}

	private Product saveTestProduct() {
		Product product = new Product();
		product.setName("test product");
		product.setDescription("test description");
		product.setPrice(BigDecimal.TEN);
		product.setBrand(brand);
		product.setCategory(subCategory);
		product.setStock(10);
		return productRepository.save(product);
	}

	private ProductEditRequest getTestProductEditRequest(long id) {
		ProductEditRequest request = new ProductEditRequest();
		request.setId(id);
		request.setName("edited name");
		request.setDescription("edited description");
		request.setPrice(BigDecimal.valueOf(15.2));
		return request;
	}
}