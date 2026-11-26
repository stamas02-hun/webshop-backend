package org.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.backend.exception.GlobalExceptionHandler;
import org.backend.exception.OrderNotFoundException;
import org.backend.model.EOrderState;
import org.backend.payload.request.OrderRequest;
import org.backend.payload.response.CartDto;
import org.backend.payload.response.CheckoutResponse;
import org.backend.payload.response.OrderResponse;
import org.backend.payload.response.OrderedItemResponse;
import org.backend.service.OrderService;
import org.backend.service.UserDetailsImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@ExtendWith(MockitoExtension.class)
public class OrderControllerTest {

	private MockMvc mockMvc;

	private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

	@Mock
	private OrderService orderService;

	@InjectMocks
	private OrderController orderController;

	@BeforeEach
	void setup() {
		mockMvc = MockMvcBuilders
				.standaloneSetup(orderController)
				.setControllerAdvice(new GlobalExceptionHandler())
				.alwaysDo(print())
				.build();
	}

	@Test
	public void shouldCreateNewOrder() throws Exception {
		OrderRequest orderRequest = createOrderRequest();
		CheckoutResponse checkoutResponse = createCheckoutResponse();

		UserDetailsImpl userDetails = createUserDetails();
		Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

		when(orderService.handleOrder(org.mockito.ArgumentMatchers.any(OrderRequest.class), anyLong())).thenReturn(checkoutResponse);

		mockMvc.perform(post("/orders/new")
				.principal(authentication)
				.contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(orderRequest))
		)
				.andExpect(status().isCreated())
				.andExpectAll(orderResponseMatchers(checkoutResponse.orderResponse(), ".orderResponse"))
				.andExpect(jsonPath("$.cartDto.id").value(checkoutResponse.cartDto().getId()))
				.andExpect(jsonPath("$.cartDto.userId").value(checkoutResponse.cartDto().getUserId()))
				.andExpect(jsonPath("$.cartDto.cartItems").isArray())
				.andExpect(jsonPath("$.cartDto.cartItems").isEmpty());

		ArgumentCaptor<OrderRequest> orderRequestCaptor = ArgumentCaptor.forClass(OrderRequest.class);
		ArgumentCaptor<Long> userIdCaptor = ArgumentCaptor.forClass(Long.class);

		verify(orderService).handleOrder(orderRequestCaptor.capture(), userIdCaptor.capture());

		OrderRequest capturedOrderRequest = orderRequestCaptor.getValue();
		Long capturedUserId = userIdCaptor.getValue();

		assertEquals(orderRequest.getOrderedItems(), capturedOrderRequest.getOrderedItems());
		assertEquals(userDetails.getId(), capturedUserId);
		assertEquals(orderRequest.getCustomerEmail(), capturedOrderRequest.getCustomerEmail());
		assertEquals(orderRequest.getCustomerName(), capturedOrderRequest.getCustomerName());
		assertEquals(orderRequest.getCustomerPhoneNumber(), capturedOrderRequest.getCustomerPhoneNumber());
		assertEquals(orderRequest.getAddressPostalCode(), capturedOrderRequest.getAddressPostalCode());
		assertEquals(orderRequest.getAddressCounty(), capturedOrderRequest.getAddressCounty());
		assertEquals(orderRequest.getAddressCity(), capturedOrderRequest.getAddressCity());
		assertEquals(orderRequest.getAddressStreet(), capturedOrderRequest.getAddressStreet());
		assertEquals(orderRequest.getAddressHouseNumber(), capturedOrderRequest.getAddressHouseNumber());
		assertEquals(orderRequest.getAdditionalInfo(), capturedOrderRequest.getAdditionalInfo());
	}

	@Test
	public void shouldPayOrder() throws Exception {
		OrderResponse orderResponse = createOrderResponse(EOrderState.PAID);

		when(orderService.handlePayment(1)).thenReturn(orderResponse);

		mockMvc.perform(post("/orders/1/pay"))
				.andExpect(status().isOk())
				.andExpectAll(orderResponseMatchers(orderResponse, ""));

		verify(orderService).handlePayment(1);
	}

	@Test
	public void shouldNotPayOrderIfOrderIdIsInvalid() throws Exception {
		mockMvc.perform(post("/orders/asd/pay"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(orderService);
	}

	@Test
	public void shouldNotPayOrderIfOrderIsNotFound() throws Exception {
		when(orderService.handlePayment(1)).thenThrow(new OrderNotFoundException("Order not found"));

		mockMvc.perform(post("/orders/1/pay"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$").value("Order not found"));

		verify(orderService).handlePayment(1);
	}

	@Test
	public void shouldReturnUsersOrders() throws Exception {
		OrderResponse orderResponse = createOrderResponse(EOrderState.PAID);

		when(orderService.getOrdersForUser(1L)).thenReturn(List.of(orderResponse));

		UserDetailsImpl userDetails = createUserDetails();
		Authentication authentication = new  UsernamePasswordAuthenticationToken(userDetails, userDetails.getPassword());

		mockMvc.perform(get("/orders/my-orders")
				.principal(authentication)
		)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpectAll(orderResponseMatchers(orderResponse, "[0]"));

		verify(orderService).getOrdersForUser(1);
	}

	@Test
	public void shouldReturnEmptyListIfNoOrdersFoundForUser() throws Exception {
		when(orderService.getOrdersForUser(1L)).thenReturn(List.of());

		UserDetailsImpl userDetails = createUserDetails();
		Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, userDetails.getPassword());

		mockMvc.perform(get("/orders/my-orders")
				.principal(authentication)
		)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$", hasSize(0)));

		verify(orderService).getOrdersForUser(1);
	}

	@Test
	public void shouldReturnOrdersByState() throws Exception {
		OrderResponse orderResponse = createOrderResponse(EOrderState.PAID);

		when(orderService.getOrdersByState(EOrderState.PAID)).thenReturn(List.of(orderResponse));

		mockMvc.perform(get("/orders/view-orders")
				.param("s", "PAID")
		)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpectAll(orderResponseMatchers(orderResponse, "[0]"));

		verify(orderService).getOrdersByState(EOrderState.PAID);
	}

	@Test
	public void shouldReturnEmptyListIfNoOrdersFoundByState() throws Exception {
		when(orderService.getOrdersByState(EOrderState.PAID)).thenReturn(List.of());

		mockMvc.perform(get("/orders/view-orders")
						.param("s", "PAID")
				)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$", hasSize(0)));

		verify(orderService).getOrdersByState(EOrderState.PAID);
	}

	@Test
	public void shouldNotReturnOrdersByStateIfStateIsMissing() throws Exception {
		mockMvc.perform(get("/orders/view-orders"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(orderService);
	}

	@Test
	public void shouldNotReturnOrdersByStateIfStateIsInvalid() throws Exception {
		mockMvc.perform(get("/orders/view-orders")
				.param("s", "asd")
		)
				.andExpect(status().isBadRequest());

		verifyNoInteractions(orderService);
	}

	@Test
	public void shouldReturnOrdersAfterPostingOrder() throws Exception {
		OrderResponse orderResponse = createOrderResponse(EOrderState.PAID);

		when(orderService.postOrder(1)).thenReturn(List.of(orderResponse));

		mockMvc.perform(put("/orders/post")
				.param("id", "1")
		)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpectAll(orderResponseMatchers(orderResponse, "[0]"));

		verify(orderService).postOrder(1);
	}

	@Test
	public void shouldReturnEmptyListAfterPostingOrderIfNoOrderFoundByState() throws Exception {
		when(orderService.postOrder(1)).thenReturn(List.of());

		mockMvc.perform(put("/orders/post")
						.param("id", "1")
				)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$", hasSize(0)));

		verify(orderService).postOrder(1);
	}

	@Test
	public void shouldNotPostOrderIfOrderIdIsMissing() throws Exception {
		mockMvc.perform(put("/orders/post"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(orderService);
	}

	@Test
	public void shouldNotPostOrderIfOrderIdIsInvalid() throws Exception {
		mockMvc.perform(put("/orders/post")
				.param("id", "asd")
		)
				.andExpect(status().isBadRequest());

		verifyNoInteractions(orderService);
	}

	@Test
	public void shouldNotPostOrderIfOrderNotFoundById() throws Exception {
		when(orderService.postOrder(1)).thenThrow(new OrderNotFoundException("Order not found"));

		mockMvc.perform(put("/orders/post")
				.param("id", "1")
		)
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$").value("Order not found"));
	}

	private UserDetailsImpl createUserDetails() {
		return new UserDetailsImpl(
				1L,
				"testuser",
				"password",
				"test@mail.com",
				Set.of()
		);
	}

	private OrderRequest createOrderRequest() {
		return new OrderRequest(
				List.of(),
				"test@mail.com",
				"Test Name",
				"+36201234567",
				"07300",
				"Test County",
				"Test City",
				"Test Street",
				"31/B",
				"Test Info"
		);
	}

	private OrderResponse createOrderResponse(EOrderState orderState) {
		ArrayList<OrderedItemResponse> orderedItemResponses = new ArrayList<>();

		for (int i = 1; i < 4; i++) {
			orderedItemResponses.add(new OrderedItemResponse(i, (short) 5, BigDecimal.valueOf(i + 1)));
		}

		return new OrderResponse(
				1L,
				BigDecimal.TEN,
				orderState,
				orderedItemResponses,
				OffsetDateTime.now(),
				null,
				null,
				"test@mail.com",
				"Test Name",
				"+36201234567",
				"07300",
				"Test County",
				"Test City",
				"Test Street",
				"31/B",
				"Test Info"
		);
	}

	private CheckoutResponse createCheckoutResponse() {
		OrderResponse orderResponse = createOrderResponse(EOrderState.AWAITING_PAYMENT);

		CartDto cartDto = new CartDto();
		cartDto.setId(2L);
		cartDto.setUserId(3L);
		cartDto.setCartItems(List.of());

		return new CheckoutResponse(orderResponse, cartDto);
	}

	private ResultMatcher[] orderResponseMatchers(OrderResponse orderResponse, String path) {
		Long[] expectedProductIds = orderResponse.items().stream().map(OrderedItemResponse::productId).toArray(Long[]::new);
		Short[] expectedQuantities = orderResponse.items().stream().map(OrderedItemResponse::quantity).toArray(Short[]::new);
		BigDecimal[] expectedPrices = orderResponse.items().stream().map(OrderedItemResponse::price).toArray(BigDecimal[]::new);

		return new ResultMatcher[] {
				jsonPath(String.format("$%s.orderId", path)).value(orderResponse.orderId()),
				jsonPath(String.format("$%s.totalPrice", path)).value(orderResponse.totalPrice().doubleValue()),
				jsonPath(String.format("$%s.state", path)).value(orderResponse.state().name()),
				jsonPath(String.format("$%s.items", path)).isArray(),
				jsonPath(String.format("$%s.items", path)).isNotEmpty(),
				jsonPath(String.format("$%s.items[*].productId", path), containsInAnyOrder(Arrays.stream(expectedProductIds).map(Long::intValue).toArray())),
				jsonPath(String.format("$%s.items[*].quantity", path), containsInAnyOrder(Arrays.stream(expectedQuantities).map(Short::intValue).toArray())),
				jsonPath(String.format("$%s.items[*].price", path), containsInAnyOrder(Arrays.stream(expectedPrices).map(BigDecimal::intValue).toArray())),
				jsonPath(String.format("$%s.createdAt", path)).isNumber(),
				jsonPath(String.format("$%s.paidAt", path)).doesNotExist(),
				jsonPath(String.format("$%s.completedAt", path)).doesNotExist(),
				jsonPath(String.format("$%s.customerEmail", path)).value(orderResponse.customerEmail()),
				jsonPath(String.format("$%s.customerName", path)).value(orderResponse.customerName()),
				jsonPath(String.format("$%s.customerPhoneNumber", path)).value(orderResponse.customerPhoneNumber()),
				jsonPath(String.format("$%s.addressPostalCode", path)).value(orderResponse.addressPostalCode()),
				jsonPath(String.format("$%s.addressCounty", path)).value(orderResponse.addressCounty()),
				jsonPath(String.format("$%s.addressCity", path)).value(orderResponse.addressCity()),
				jsonPath(String.format("$%s.addressStreet", path)).value(orderResponse.addressStreet()),
				jsonPath(String.format("$%s.addressHouseNumber", path)).value(orderResponse.addressHouseNumber()),
				jsonPath(String.format("$%s.additionalInfo", path)).value(orderResponse.additionalInfo())

		};
	}
}
