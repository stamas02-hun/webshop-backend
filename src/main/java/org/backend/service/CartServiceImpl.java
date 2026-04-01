package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.exception.InsufficientStockException;
import org.backend.exception.InvalidQuantityException;
import org.backend.exception.ProductNotFoundException;
import org.backend.exception.UserNotFoundException;
import org.backend.model.Cart;
import org.backend.model.CartItem;
import org.backend.model.Discount;
import org.backend.model.Product;
import org.backend.payload.request.MergeCartRequest;
import org.backend.payload.response.CartDto;
import org.backend.payload.response.CartItemDto;
import org.backend.repository.CartItemRepository;
import org.backend.repository.CartRepository;
import org.backend.repository.ProductRepository;
import org.backend.repository.UserRepository;
import org.backend.service.dto.ProductDiscountContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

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
			if (quantity > product.getStock()) {
				throw new InsufficientStockException("Insufficient stock for product " + product.getName());
			}
            CartItem newCartItem = new CartItem();
            newCartItem.setCart(cart);
            newCartItem.setProduct(product);
            newCartItem.setQuantity(0);
            return newCartItem;
        });
		if (cartItem.getQuantity() + quantity < product.getStock()) {
			cartItem.setQuantity(cartItem.getQuantity() + quantity);
			cartItemRepository.save(cartItem);
		} else {
			throw new InsufficientStockException("Insufficient stock for product " + product.getName());
		}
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
		CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId).orElseThrow(() -> new ProductNotFoundException("Can't find specified cart item!"));
		cartItemRepository.delete(item);

        return getUserCart(userId);
    }

	@Override
	@Transactional
	public CartDto clearCart(Long userId) {
		Cart cart = getCart(userId);
		cart.getCartItems().clear();
		return getUserCart(userId);
	}

	@Override
	public CartDto mergeGuestCart(MergeCartRequest request) {
		Cart cart = getCart(request.userId());
		List<CartItem> existingItems = cartItemRepository.findByCartId(cart.getId());

		Map<Long, CartItem> existingItemsMap = existingItems.stream().collect(Collectors.toMap(item -> item.getProduct().getId(), item -> item));
		Set<Long> guestCartProductIds = Arrays.stream(request.items()).map(item -> item.getProduct().getId()).collect(Collectors.toSet());
		Map<Long, Product> productMap = productRepository.findAllById(guestCartProductIds).stream().collect(Collectors.toMap(Product::getId, product -> product));

		List<CartItem> itemsToSave = new ArrayList<>();

		for (CartItemDto dto : request.items()) {
			CartItem cartItem = existingItemsMap.get(dto.getProduct().getId());

			if (cartItem == null) {
				cartItem = new CartItem();
				cartItem.setCart(cart);
				cartItem.setProduct(productMap.get(dto.getProduct().getId()));
				cartItem.setQuantity(0);
			}

			int newQuantity = cartItem.getQuantity() + dto.getQuantity();

			if (dto.getQuantity() <= 0) {
				throw new InvalidQuantityException(String.format("Provided quantity (%d) is invalid for product: %s", dto.getQuantity(), dto.getProduct().getName()));
			}
			if (newQuantity > productMap.get(dto.getProduct().getId()).getStock()) {
				throw new InsufficientStockException("Insufficient stock for product " + dto.getProduct().getName());
			}

			cartItem.setQuantity(cartItem.getQuantity() + dto.getQuantity());
			itemsToSave.add(cartItem);
		}

		cartItemRepository.saveAll(itemsToSave);

		return getUserCart(request.userId());
	}

    private Cart getCart(Long userId) {
        return cartRepository.findCartByUserId(userId).orElseGet(() -> {
            Cart newCart = new Cart();
            newCart.setUser(userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found")));
            return cartRepository.save(newCart);
        });
    }
}
