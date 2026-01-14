package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.exception.ProductNotFoundException;
import org.backend.exception.UserNotFoundException;
import org.backend.model.Cart;
import org.backend.model.CartItem;
import org.backend.model.Product;
import org.backend.payload.response.CartDto;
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
    private final ProductRepository productRepository; //ProductService!!!!
    private final UserRepository userRepository; //UserService!!!!

    @Override
    public CartDto getUserCart(Long userId) {
        return new CartDto(getCart(userId));
    }

    @Override
    public CartDto addProductToCart(Long userId, Long productId, int quantity) {
        Cart cart = getCart(userId);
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
    public CartDto updateProductQuantity(Long userId, Long productId, int quantity) {
        Cart cart = getCart(userId);
        CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId).orElseThrow();
        cartItem.setQuantity(quantity);
        cartItemRepository.save(cartItem);

        return getUserCart(userId);
    }

    @Override
    public CartDto removeProductFromCart(Long userId, Long productId) {
        Cart cart = getCart(userId);
        cartItemRepository.findByCartIdAndProductId(cart.getId(), productId).ifPresent(cartItemRepository::delete);

        return getUserCart(userId);
    }

    private Cart getCart(Long userId) {
        return cartRepository.findCartByUserId(userId).orElseGet(() -> {
            Cart newCart = new Cart();
            newCart.setUser(userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found")));
            return cartRepository.save(newCart);
        });
    }
}
