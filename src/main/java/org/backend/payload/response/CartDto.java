package org.backend.payload.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.backend.model.Cart;

import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
@NoArgsConstructor
public class CartDto {
	private long id;

	private long userId;

	private List<CartItemDto> cartItems;

	public CartDto(Cart cart) {
		this.id = cart.getId();
		this.userId = cart.getUser().getId();
		this.cartItems = cart.getCartItems().stream().map(CartItemDto::new).collect(Collectors.toList());
	}
}
