package org.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.backend.model.*;
import org.backend.payload.request.OrderRequest;
import org.backend.payload.request.OrderedItemRequest;
import org.backend.repository.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class OrderServiceIntegrationTest {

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
	private DiscountRepository discountRepository;

	@Autowired
	private ObjectMapper mapper;

	private SubCategory subCategory;
	private Picture picture;
	private Brand brand = new Brand();
	private User user = new User();
	private Product product;
	private Cart cart;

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

		picture = pictureRepository.save(new Picture("test.png", "test-sm.png", "test-md.png"));

		brand.setName("test brand");
		brand.setPicture(picture);
		brand = brandRepository.save(brand);

		user.setUsername("testUser");
		user.setEmail("test@mail.com");
		user.setPassword("$2a$10$/LWijxs5Hsm2QVkLZxEK3OnlCBa6xlrN1MKX7dy.OSRZhePX82uc2");
		user.setRoles(Set.of(roleRepository.findByRole(ERole.ROLE_USER).orElseThrow()));
		user = userRepository.save(user);
	}

	@BeforeEach
	void init() {
		cartItemRepository.deleteAll();
		cartRepository.deleteAll();
		product = saveTestProduct();
		cart = new Cart();
		cart.setUser(user);
		cart.setCartItems(new ArrayList<>());
		cartRepository.save(cart);
		discountRepository.deleteAll();
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldPlaceNewOrderAndAdjustProductStock() throws Exception {
		cart.getCartItems().add(cartItemRepository.save(new CartItem(cart, product, 1)));
		cartRepository.save(cart);

		OrderRequest orderRequest = createOrderRequest(List.of(new OrderedItemRequest(product.getId(), (short) 1)));

		mockMvc.perform(post("/orders/new")
				.contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(orderRequest))
		)
				.andExpectAll(orderResponseMatchers(orderRequest, product.getPrice().doubleValue()));

		Product updatedProduct = productRepository.findById(product.getId()).orElseThrow();

		assertEquals(product.getStock() - orderRequest.getOrderedItems().getFirst().quantity(), updatedProduct.getStock());
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldCalculateDiscountedPriceWhenOrderIsPlaced() throws Exception {
		Discount discount = saveTestDiscountForProduct(product.getId(), 10);

		cart.getCartItems().add(new CartItem(
				cart,
				product,
				1
		));

		cart = cartRepository.save(cart);

		OrderRequest orderRequest = createOrderRequest(List.of(new OrderedItemRequest(product.getId(), (short) 1)));

		mockMvc.perform(post("/orders/new")
				.contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(orderRequest))
		)
				.andExpectAll(orderResponseMatchers(orderRequest, product.getPrice().doubleValue() * (1 - discount.getValue() / 100)));

		Product updatedProduct = productRepository.findById(product.getId()).orElseThrow();

		assertEquals(product.getStock() - orderRequest.getOrderedItems().getFirst().quantity(), updatedProduct.getStock());
	}

	@Test
	@WithUserDetails(value = "testUser")
	public void shouldCalculateDiscountedPriceWhenMultipleDiscountsAreAvailable() throws Exception {
		Discount productDiscount = saveTestDiscountForProduct(product.getId(), 10);
		Discount categoryDiscount = saveTestDiscountForCategory(product.getCategory().getId(), 15);

		cart.getCartItems().add(new CartItem(
				cart,
				product,
				1
		));

		cart = cartRepository.save(cart);

		OrderRequest orderRequest = createOrderRequest(List.of(new OrderedItemRequest(product.getId(), (short) 1)));

		mockMvc.perform(post("/orders/new")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(orderRequest))
				)
				.andExpectAll(orderResponseMatchers(orderRequest, product.getPrice().doubleValue() * (1 - categoryDiscount.getValue() / 100)));

		Product updatedProduct = productRepository.findById(product.getId()).orElseThrow();

		assertEquals(product.getStock() - orderRequest.getOrderedItems().getFirst().quantity(), updatedProduct.getStock());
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

	private OrderRequest createOrderRequest(List<OrderedItemRequest> orderedItems) {
		OrderRequest request = new OrderRequest();
		request.setOrderedItems(orderedItems);
		request.setUserId(user.getId());
		request.setCustomerEmail(user.getEmail());
		request.setCustomerName("Test Customer");
		request.setCustomerPhoneNumber("06201234567");
		request.setAddressPostalCode("012345");
		request.setAddressCounty("Test county");
		request.setAddressCity("Test City");
		request.setAddressStreet("Test Street");
		request.setAddressHouseNumber("10/a");
		request.setAdditionalInfo("Test info");
		return request;
	}

	private Discount saveTestDiscountForProduct(long productId, int value) {
		Discount discount = new Discount();
		discount.setAppliesTo(EAppliesTo.PRODUCT);
		discount.setTarget(productId);
		discount.setStartTime(OffsetDateTime.now());
		discount.setEndTime(OffsetDateTime.now().plusDays(10));
		discount.setValue(value);
		discount.setActive(true);
		discount.setValue(value);
		return discountRepository.save(discount);
	}

	private Discount saveTestDiscountForCategory(long categoryId, int value) {
		Discount discount = new Discount();
		discount.setAppliesTo(EAppliesTo.CATEGORY);
		discount.setTarget(categoryId);
		discount.setStartTime(OffsetDateTime.now());
		discount.setEndTime(OffsetDateTime.now().plusDays(10));
		discount.setValue(value);
		discount.setActive(true);
		discount.setValue(value);
		return discountRepository.save(discount);
	}

	private ResultMatcher[] orderResponseMatchers(OrderRequest orderRequest, double price) {
		return new ResultMatcher[] {
				status().isCreated(),
				jsonPath("$.orderResponse.orderId").isNumber(),
				jsonPath("$.orderResponse.totalPrice").value(price),
				jsonPath("$.orderResponse.state").value("AWAITING_PAYMENT"),
				jsonPath("$.orderResponse.items").isArray(),
				jsonPath("$.orderResponse.items", hasSize(1)),
				jsonPath("$.orderResponse.items[0].productId").value(product.getId()),
				jsonPath("$.orderResponse.items[0].quantity").value(1),
				jsonPath("$.orderResponse.items[0].price").value(price),
				jsonPath("$.orderResponse.customerEmail").value(user.getEmail()),
				jsonPath("$.orderResponse.customerName").value(orderRequest.getCustomerName()),
				jsonPath("$.orderResponse.customerPhoneNumber").value(orderRequest.getCustomerPhoneNumber()),
				jsonPath("$.orderResponse.addressPostalCode").value(orderRequest.getAddressPostalCode()),
				jsonPath("$.orderResponse.addressCounty").value(orderRequest.getAddressCounty()),
				jsonPath("$.orderResponse.addressCity").value(orderRequest.getAddressCity()),
				jsonPath("$.orderResponse.addressStreet").value(orderRequest.getAddressStreet()),
				jsonPath("$.orderResponse.addressHouseNumber").value(orderRequest.getAddressHouseNumber()),
				jsonPath("$.orderResponse.additionalInfo").value(orderRequest.getAdditionalInfo()),
				jsonPath("$.cartDto.id").isNumber(),
				jsonPath("$.cartDto.userId").value(user.getId()),
				jsonPath("$.cartDto.cartItems").isArray(),
				jsonPath("$.cartDto.cartItems").isEmpty()
		};
	}
}
