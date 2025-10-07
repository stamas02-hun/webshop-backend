package org.backend.service;

import org.backend.model.Cart;

public interface CartService {

    public Cart getUserCart(Long userId);

    public Cart addProductToCart(Long userId, Long productId, int quantity);

    public Cart updateProductQuantity(Long userId, Long productId, int quantity);

    public Cart removeProductFromCart(Long userId, Long productId);
}
