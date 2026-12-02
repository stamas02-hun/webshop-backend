package org.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.backend.model.*;
import org.backend.payload.request.MergeCartRequest;
import org.backend.payload.response.CartItemDto;
import org.backend.payload.response.ProductDto;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CartServiceIntegrationTest {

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
	private CartRepository cartRepository;

	@Autowired
	private CartItemRepository cartItemRepository;

	@Autowired
	private ObjectMapper objectMapper;

	private Picture picture;

	private Product product;

	private SubCategory subCategory;

	private Brand brand = new Brand();

	private User user = new User();


	@BeforeAll
	void setup() {
		productRepository.deleteAll();
		brandRepository.deleteAll();
		categoryRepository.deleteAll();
		subCategoryRepository.deleteAll();
		userRepository.deleteAll();

		Category category = new Category();
		subCategory = subCategoryRepository.save(new SubCategory("test subcategory"));
		category.setName("test category");
		category.setIcon("test icon");
		category.setIconImport("test icon import");
		category.setSubCategories(Set.of(subCategory));
		categoryRepository.save(category);

		picture = pictureRepository.save(new Picture("test.png", "test-md.png", "test-sm.png"));

		brand.setName("test brand");
		brand.setPicture(picture);
		brand = brandRepository.save(brand);

		user.setUsername("testUser");
		user.setEmail("test@mail.com");
		user.setPassword("$2a$10$/LWijxs5Hsm2QVkLZxEK3OnlCBa6xlrN1MKX7dy.OSRZhePX82uc2");
		user.setRoles(Set.of(roleRepository.findByRole(ERole.ROLE_USER).orElseThrow()));
		user = userRepository.save(user);

		Cart cart = new Cart();
		cart.setUser(user);
		cart.setCartItems(new ArrayList<>());
		cartRepository.save(cart);
	}

	@BeforeEach
	void init() {
		cartItemRepository.deleteAll();
		productRepository.deleteAll();
		product = saveTestProduct();
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldAddProductToUserCart() throws Exception {
		mockMvc.perform(addToCart(product.getId(), 1))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartItems").exists())
				.andExpect(jsonPath("$.cartItems.size()").value(1))
				.andExpect(jsonPath("$.cartItems[0].product.id").value(product.getId()))
				.andExpect(jsonPath("$.cartItems[0].product.name").value(product.getName()))
				.andExpect(jsonPath("$.cartItems[0].product.description").value(product.getDescription()))
				.andExpect(jsonPath("$.cartItems[0].product.brandId").value(brand.getId()))
				.andExpect(jsonPath("$.cartItems[0].product.brandName").value(brand.getName()))
				.andExpect(jsonPath("$.cartItems[0].product.categoryId").value(subCategory.getId()))
				.andExpect(jsonPath("$.cartItems[0].product.categoryName").value(subCategory.getName()))
				.andExpect(jsonPath("$.cartItems[0].product.picturePaths.size()").value(1))
				.andExpect(jsonPath("$.cartItems[0].product.picturePaths[0]").value(picture.getPath()))
				.andExpect(jsonPath("$.cartItems[0].quantity").value(1));
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldNotAddInvalidProductToUserCart() throws Exception {
		mockMvc.perform(addToCart(9999L, 1))
				.andExpect(status().isNotFound());
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldNotAddProductToUserCartIfQuantityIsInvalid() throws Exception {
		mockMvc.perform(addToCart(product.getId(), 0))
				.andExpect(status().isBadRequest());

		mockMvc.perform(addToCart(product.getId(), -1))
				.andExpect(status().isBadRequest());
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldAddMultipleProductsToUserCart() throws Exception {
		mockMvc.perform(addToCart(product.getId(), 3))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartItems").exists())
				.andExpect(jsonPath("$.cartItems.size()").value(1))
				.andExpect(jsonPath("$.cartItems[0].product.id").value(product.getId()))
				.andExpect(jsonPath("$.cartItems[0].product.name").value(product.getName()))
				.andExpect(jsonPath("$.cartItems[0].product.description").value(product.getDescription()))
				.andExpect(jsonPath("$.cartItems[0].product.brandId").value(brand.getId()))
				.andExpect(jsonPath("$.cartItems[0].product.brandName").value(brand.getName()))
				.andExpect(jsonPath("$.cartItems[0].product.categoryId").value(subCategory.getId()))
				.andExpect(jsonPath("$.cartItems[0].product.categoryName").value(subCategory.getName()))
				.andExpect(jsonPath("$.cartItems[0].product.picturePaths.size()").value(1))
				.andExpect(jsonPath("$.cartItems[0].product.picturePaths[0]").value(picture.getPath()))
				.andExpect(jsonPath("$.cartItems[0].quantity").value(3));
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldNotAddProductsToUserCartIfQuantityExceedsProductStock() throws Exception {
		mockMvc.perform(addToCart(product.getId(), product.getStock() + 1))
				.andExpect(status().isBadRequest());

		mockMvc.perform(addToCart(product.getId(), 1))
				.andExpect(status().isOk());

		mockMvc.perform(addToCart(product.getId(), product.getStock()))
				.andExpect(status().isBadRequest());
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldIncreaseProductQuantityIfAlreadyInCart() throws Exception {
		mockMvc.perform(addToCart(product.getId(), 1))
				.andExpect(status().isOk());

		mockMvc.perform(addToCart(product.getId(), 1))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartItems").exists())
				.andExpect(jsonPath("$.cartItems.size()").value(1))
				.andExpect(jsonPath("$.cartItems[0].product.id").value(product.getId()))
				.andExpect(jsonPath("$.cartItems[0].product.name").value(product.getName()))
				.andExpect(jsonPath("$.cartItems[0].product.description").value(product.getDescription()))
				.andExpect(jsonPath("$.cartItems[0].product.brandId").value(brand.getId()))
				.andExpect(jsonPath("$.cartItems[0].product.brandName").value(brand.getName()))
				.andExpect(jsonPath("$.cartItems[0].product.categoryId").value(subCategory.getId()))
				.andExpect(jsonPath("$.cartItems[0].product.categoryName").value(subCategory.getName()))
				.andExpect(jsonPath("$.cartItems[0].product.picturePaths.size()").value(1))
				.andExpect(jsonPath("$.cartItems[0].product.picturePaths[0]").value(picture.getPath()))
				.andExpect(jsonPath("$.cartItems[0].quantity").value(2));
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldGetUserCart() throws Exception {
		mockMvc.perform(get("/cart"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartItems").exists())
				.andExpect(jsonPath("$.cartItems.size()").value(0));

		mockMvc.perform(addToCart(product.getId(), 5));

		mockMvc.perform(get("/cart"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartItems").exists())
				.andExpect(jsonPath("$.cartItems.size()").value(1))
				.andExpect(jsonPath("$.cartItems[0].product.id").value(product.getId()))
				.andExpect(jsonPath("$.cartItems[0].product.name").value(product.getName()))
				.andExpect(jsonPath("$.cartItems[0].product.description").value(product.getDescription()))
				.andExpect(jsonPath("$.cartItems[0].product.brandId").value(brand.getId()))
				.andExpect(jsonPath("$.cartItems[0].product.brandName").value(brand.getName()))
				.andExpect(jsonPath("$.cartItems[0].product.categoryId").value(subCategory.getId()))
				.andExpect(jsonPath("$.cartItems[0].product.categoryName").value(subCategory.getName()))
				.andExpect(jsonPath("$.cartItems[0].product.picturePaths.size()").value(1))
				.andExpect(jsonPath("$.cartItems[0].product.picturePaths[0]").value(picture.getPath()))
				.andExpect(jsonPath("$.cartItems[0].quantity").value(5));
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldRemoveProductFromUserCart() throws Exception {
		Product newProduct = saveAlternateProduct();

		mockMvc.perform(addToCart(product.getId(), 1))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartItems").exists())
				.andExpect(jsonPath("$.cartItems.size()").value(1));

		mockMvc.perform(addToCart(newProduct.getId(), 1))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartItems").exists())
				.andExpect(jsonPath("$.cartItems.size()").value(2));

		mockMvc.perform(delete("/cart/remove").param("productId", String.valueOf(product.getId())))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartItems").exists())
				.andExpect(jsonPath("$.cartItems.size()").value(1))
				.andExpect(jsonPath("$.cartItems[0].product.id").value(newProduct.getId()));
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldNotRemoveProductFromUserCartIfNotFound() throws Exception {
		mockMvc.perform(delete("/cart/remove").param("productId", String.valueOf(product.getId())))
				.andExpect(status().isNotFound());

		mockMvc.perform(delete("/cart/remove").param("productId", "9999"))
				.andExpect(status().isNotFound());
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldClearCart() throws Exception {
		Product newProduct = saveAlternateProduct();

		mockMvc.perform(addToCart(product.getId(), 1))
				.andExpect(status().isOk());

		mockMvc.perform(addToCart(newProduct.getId(), 1))
				.andExpect(status().isOk());

		mockMvc.perform(delete("/cart/clear"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartItems").exists())
				.andExpect(jsonPath("$.cartItems.size()").value(0));
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldClearEmptyCart() throws Exception {
		mockMvc.perform(delete("/cart/clear"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartItems").exists())
				.andExpect(jsonPath("$.cartItems.size()").value(0));
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldMergeUserCartWithGuestCart() throws Exception {
		mockMvc.perform(addToCart(product.getId(), 1))
				.andExpect(status().isOk());

		Product newProduct = saveAlternateProduct();
		MergeCartRequest request = getMergeCartRequest(newProduct, 1);

		mockMvc.perform(put("/cart/merge-guest-cart").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartItems").exists())
				.andExpect(jsonPath("$.cartItems.size()").value(2));
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldMergeUserCartWithGuestCartWithSameProduct() throws Exception {
		mockMvc.perform(addToCart(product.getId(), 1));

		MergeCartRequest request = getMergeCartRequest(product, 1);

		mockMvc.perform(put("/cart/merge-guest-cart").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartItems").exists())
				.andExpect(jsonPath("$.cartItems.size()").value(1))
				.andExpect(jsonPath("$.cartItems[0].product.id").value(product.getId()))
				.andExpect(jsonPath("$.cartItems[0].product.name").value(product.getName()))
				.andExpect(jsonPath("$.cartItems[0].product.description").value(product.getDescription()))
				.andExpect(jsonPath("$.cartItems[0].product.brandId").value(brand.getId()))
				.andExpect(jsonPath("$.cartItems[0].product.brandName").value(brand.getName()))
				.andExpect(jsonPath("$.cartItems[0].product.categoryId").value(subCategory.getId()))
				.andExpect(jsonPath("$.cartItems[0].product.categoryName").value(subCategory.getName()))
				.andExpect(jsonPath("$.cartItems[0].product.picturePaths.size()").value(1))
				.andExpect(jsonPath("$.cartItems[0].product.picturePaths[0]").value(picture.getPath()))
				.andExpect(jsonPath("$.cartItems[0].quantity").value(2));
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldNotMergeGuestCartToUserCartIfStockIsExceeded() throws Exception {
		mockMvc.perform(addToCart(product.getId(), 1));

		MergeCartRequest request = getMergeCartRequest(product, product.getStock());

		mockMvc.perform(put("/cart/merge-guest-cart").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/cart"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartItems").exists())
				.andExpect(jsonPath("$.cartItems.size()").value(1))
				.andExpect(jsonPath("$.cartItems[0].quantity").value(1));

		Product newProduct = saveAlternateProduct();

		Product[] products = new Product[]{product, newProduct};
		int[] quantities = new int[]{1, newProduct.getStock() + 1};

		request = getMergeCartRequest(products, quantities);

		mockMvc.perform(put("/cart/merge-guest-cart").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/cart"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartItems").exists())
				.andExpect(jsonPath("$.cartItems.size()").value(1))
				.andExpect(jsonPath("$.cartItems[0].quantity").value(1));
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldNotMergeGuestCartWithUserCartIfQuantityIsInvalid() throws Exception {
		mockMvc.perform(addToCart(product.getId(), 1));

		MergeCartRequest request = getMergeCartRequest(product, 0);

		mockMvc.perform(put("/cart/merge-guest-cart").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isBadRequest());

		request = getMergeCartRequest(product, -1);

		mockMvc.perform(put("/cart/merge-guest-cart").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isBadRequest());
	}

	private Product saveTestProduct() {
		Product newProduct = new Product();
		newProduct.setName("test product");
		newProduct.setDescription("test product description");
		newProduct.setBrand(brand);
		newProduct.setPrice(BigDecimal.TEN);
		newProduct.setStock(10);
		newProduct.setCategory(subCategory);
		newProduct.setPictures(Set.of(picture));
		return productRepository.save(newProduct);
	}

	private static MockHttpServletRequestBuilder addToCart(long productId, int quantity) {
		return post("/cart/add")
				.param("productId", String.valueOf(productId))
				.param("quantity", String.valueOf(quantity));
	}

	private Product saveAlternateProduct() {
		Product newProduct = new Product();
		newProduct.setName("new product");
		newProduct.setDescription("test description");
		newProduct.setBrand(product.getBrand());
		newProduct.setCategory(product.getCategory());
		newProduct.setStock(10);
		newProduct.setPrice(product.getPrice());
		newProduct.setPictures(product.getPictures());
		return productRepository.save(newProduct);
	}

	private ProductDto getProductDto(Product newProduct) {
		ProductDto productDto = new ProductDto();
		productDto.setId(newProduct.getId());
		productDto.setCategoryId(subCategory.getId());
		productDto.setCategoryName(subCategory.getName());
		productDto.setBrandId(brand.getId());
		productDto.setBrandName(brand.getName());
		productDto.setBrandPicturePath(picture.getPath());
		productDto.setName(newProduct.getName());
		productDto.setDescription(newProduct.getDescription());
		productDto.setPicturePaths(Set.of(picture.getPath()));
		productDto.setPrice(newProduct.getPrice());
		productDto.setStock(newProduct.getStock());
		return productDto;
	}

	private MergeCartRequest getMergeCartRequest(Product product, int quantity) {
		ProductDto productDto = getProductDto(product);

		CartItemDto cartItemDto = new CartItemDto();
		cartItemDto.setQuantity(quantity);
		cartItemDto.setProduct(productDto);

		return new MergeCartRequest(new CartItemDto[]{cartItemDto});
	}

	private MergeCartRequest getMergeCartRequest(Product[] products, int[] quantities) {
		ArrayList<CartItemDto> cartItemDtos = new ArrayList<>();

		for (int i = 0; i < products.length; i++) {
			ProductDto productDto = getProductDto(products[i]);

			CartItemDto cartItemDto = new CartItemDto();
			cartItemDto.setQuantity(quantities[i]);
			cartItemDto.setProduct(productDto);

			cartItemDtos.add(cartItemDto);
		}

		return new MergeCartRequest(cartItemDtos.toArray(CartItemDto[]::new));
	}
}
