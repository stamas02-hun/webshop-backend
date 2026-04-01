package org.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.backend.payload.request.MergeCartRequest;
import org.backend.payload.response.CartDto;
import org.backend.service.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CartController.class)
public class CartControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private CartService cartService;

	@Autowired
	private ObjectMapper objectMapper;

	@TestConfiguration
	static class CartControllerTestContext {

		@Bean
		public CartService cartService() {
			return Mockito.mock(CartService.class);
		}
	}

	private CartDto cartDto;

	@BeforeEach
	public void setup() {
		cartDto = new CartDto();
		cartDto.setId(1L);
		cartDto.setUserId(1L);
		cartDto.setCartItems(List.of());
	}

	@Test
	@WithMockUser
	public void shouldReturnUserCart() throws Exception {
		when(cartService.getUserCart(1L)).thenReturn(cartDto);

		mockMvc.perform(get("/cart").param("userId", String.valueOf(cartDto.getUserId())))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.userId").value(cartDto.getUserId()))
				.andExpect(jsonPath("$.id").value(cartDto.getId()))
				.andExpect(jsonPath("$.cartItems").isArray())
				.andExpect(jsonPath("$.cartItems").isEmpty());

		verify(cartService).getUserCart(1L);
	}

	@Test
	@WithMockUser
	public void shouldAddItemToCart() throws Exception {
		when(cartService.addProductToCart(1L, 1L, 1)).thenReturn(cartDto);

		mockMvc.perform(post("/cart/add")
						.with(csrf())
						.param("userId", String.valueOf(cartDto.getUserId()))
						.param("productId", "1")
						.param("quantity", "1")
				)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(cartDto.getId()))
				.andExpect(jsonPath("$.cartItems").isArray())
				.andExpect(jsonPath("$.cartItems").isEmpty());

		verify(cartService).addProductToCart(1L, 1L, 1);
	}

	@Test
	@WithMockUser
	public void shouldUpdateItemQuantity() throws Exception {
		when(cartService.updateProductQuantity(cartDto.getUserId(), 1L, 1)).thenReturn(cartDto);

		mockMvc.perform(put("/cart/update")
						.with(csrf())
						.param("userId", String.valueOf(cartDto.getUserId()))
						.param("productId", "1")
						.param("quantity", "1")
				)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(cartDto.getId()))
				.andExpect(jsonPath("$.cartItems").isArray())
				.andExpect(jsonPath("$.cartItems").isEmpty());

		verify(cartService).updateProductQuantity(cartDto.getUserId(), 1L, 1);
	}

	@Test
	@WithMockUser
	public void shouldDeleteItemFromCart() throws Exception {
		when(cartService.removeProductFromCart(cartDto.getUserId(), 1L)).thenReturn(cartDto);

		mockMvc.perform(delete("/cart/remove")
						.with(csrf())
						.param("userId", String.valueOf(cartDto.getUserId()))
						.param("productId", "1")
				)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(cartDto.getId()))
				.andExpect(jsonPath("$.cartItems").isArray())
				.andExpect(jsonPath("$.cartItems").isEmpty());

		verify(cartService).removeProductFromCart(cartDto.getUserId(), 1L);
	}

	@Test
	@WithMockUser
	public void shouldClearCart() throws Exception {
		when(cartService.clearCart(1L)).thenReturn(cartDto);

		mockMvc.perform(delete("/cart/clear")
						.with(csrf())
						.param("userId", String.valueOf(cartDto.getUserId()))
				)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(cartDto.getId()))
				.andExpect(jsonPath("$.cartItems").isArray())
				.andExpect(jsonPath("$.cartItems").isEmpty());

		verify(cartService).clearCart(1L);
	}

	@Test
	@WithMockUser
	public void shouldMergeGuestCart() throws Exception {
		MergeCartRequest request = new MergeCartRequest(cartDto.getUserId(), null);

		when(cartService.mergeGuestCart(request)).thenReturn(cartDto);

		mockMvc.perform(put("/cart/merge-guest-cart")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON_VALUE)
						.content(objectMapper.writeValueAsString(request))
				)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.userId").value(cartDto.getUserId()))
				.andExpect(jsonPath("$.id").value(cartDto.getId()))
				.andExpect(jsonPath("$.cartItems").isArray())
				.andExpect(jsonPath("$.cartItems").isEmpty());

		verify(cartService).mergeGuestCart(request);
	}
}
