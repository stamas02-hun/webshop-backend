package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.exception.ProductNotFoundException;
import org.backend.exception.UserNotFoundException;
import org.backend.model.Cart;
import org.backend.model.CartItem;
import org.backend.model.Product;
import org.backend.repository.CartItemRepository;
import org.backend.repository.CartRepository;
import org.backend.repository.ProductRepository;
import org.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Override
    public Cart getUserCart(Long userId) {
        return cartRepository.findCartByUserId(userId).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUser(userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found")));
            return cartRepository.save(cart);
        });
    }

    @Override
    public Cart addProductToCart(Long userId, Long productId, int quantity) {
        Cart cart = getUserCart(userId);
        Product product = productRepository.findById(productId).orElseThrow(() -> new ProductNotFoundException("Product not found"));
        CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId).orElseGet(() -> {
            CartItem newCartItem = new CartItem();
            newCartItem.setCart(cart);
            newCartItem.setProduct(product);
            newCartItem.setQuantity(0);
            return newCartItem;
        });
        cartItem.setQuantity(cartItem.getQuantity() + quantity);
        cartItemRepository.save(cartItem);

        return getUserCart(userId);
    }

    @Override
    public Cart updateProductQuantity(Long userId, Long productId, int quantity) {
        Cart cart = getUserCart(userId);
        CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId).orElseThrow();
        cartItem.setQuantity(quantity);
        cartItemRepository.save(cartItem);

        return getUserCart(userId);
    }

    @Override
    public Cart removeProductFromCart(Long userId, Long productId) {
        Cart cart = getUserCart(userId);
        cartItemRepository.findByCartIdAndProductId(cart.getId(), productId).ifPresent(cartItemRepository::delete);

        return getUserCart(userId);
    }
}
