package org.backend.payload.response;

import lombok.Getter;
import lombok.Setter;
import org.backend.model.Cart;
import org.backend.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
public class CartDto {
	private long id;

	private List<CartItemDto> cartItems;

	public CartDto(Cart cart) {
		this.id = cart.getId();
		this.cartItems = cart.getCartItems().stream().map(CartItemDto::new).collect(Collectors.toList());
	}
}
