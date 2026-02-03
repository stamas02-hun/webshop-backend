package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.exception.ProductNotFoundException;
import org.backend.exception.UserNotFoundException;
import org.backend.model.Cart;
import org.backend.model.CartItem;
import org.backend.model.Discount;
import org.backend.model.Product;
import org.backend.payload.response.CartDto;
import org.backend.repository.CartItemRepository;
import org.backend.repository.CartRepository;
import org.backend.repository.ProductRepository;
import org.backend.repository.UserRepository;
import org.backend.service.dto.ProductDiscountContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository; //ProductService!!!!
    private final UserRepository userRepository; //UserService!!!!
	private final DiscountService discountService;

	@Override
    public CartDto getUserCart(Long userId) {
		CartDto cart = new CartDto(getCart(userId));
		List<ProductDiscountContext> discountContexts = cart.getCartItems().stream().map(i -> new ProductDiscountContext(i.getProduct().getId(), i.getProduct().getCategoryId())).toList();
		Map<Long, Discount> discounts = discountService.getDiscountsForProducts(discountContexts);
		cart.getCartItems().forEach(i -> {
			if (discounts.get(i.getProduct().getId()) != null) {
				i.getProduct().setDiscount(discounts.get(i.getProduct().getId()).getValue());
				i.getProduct().setDiscountedPrice(i.getProduct().getPrice().multiply(BigDecimal.valueOf(100 - i.getProduct().getDiscount()).divide(BigDecimal.valueOf(100))));
			}
		});

		return cart;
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

	@Override
	@Transactional
	public CartDto clearCart(Long userId) {
		Cart cart = getCart(userId);
		cart.getCartItems().clear();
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
