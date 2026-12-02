package org.backend.service;

import org.backend.payload.request.MergeCartRequest;
import org.backend.payload.response.CartDto;

public interface CartService {

    public CartDto getUserCart(Long userId);

    public CartDto addProductToCart(Long userId, Long productId, int quantity);

    public CartDto updateProductQuantity(Long userId, Long productId, int quantity);

    public CartDto removeProductFromCart(Long userId, Long productId);

	public CartDto clearCart(Long userId);

	public CartDto mergeGuestCart(MergeCartRequest request, long userId);
}
