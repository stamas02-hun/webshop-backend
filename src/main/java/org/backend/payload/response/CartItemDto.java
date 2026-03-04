package org.backend.payload.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.backend.model.CartItem;

@Getter
@Setter
@NoArgsConstructor
public class CartItemDto {

	private long id;

	private ProductDto product;

	private int quantity;

	public CartItemDto(CartItem cartItem) {
		this.id = cartItem.getId();
		this.product = new ProductDto(cartItem.getProduct());
		this.quantity = cartItem.getQuantity();
	}
}