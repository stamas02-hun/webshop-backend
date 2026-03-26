package org.backend.controller;

import lombok.RequiredArgsConstructor;
import org.backend.payload.request.MergeCartRequest;
import org.backend.payload.response.CartDto;
import org.backend.service.CartService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public CartDto getUserCart(@RequestParam Long userId) {
        return cartService.getUserCart(userId);
    }

    @PostMapping("/add")
    public CartDto addProductToCart(@RequestParam Long userId, @RequestParam Long productId, @RequestParam(defaultValue = "1") Integer quantity) {
        return cartService.addProductToCart(userId, productId, quantity);
    }

	// remove
    @PutMapping("/update")
    public CartDto updateItemQuantity(@RequestParam Long userId, @RequestParam Long productId, @RequestParam Integer quantity) {
        return cartService.updateProductQuantity(userId, productId, quantity);
    }

    @DeleteMapping("/remove")
    public CartDto removeProductFromCart(@RequestParam Long userId, @RequestParam Long productId) {
        return cartService.removeProductFromCart(userId, productId);
    }

	@DeleteMapping("/clear")
	public CartDto clearCart(@RequestParam Long userId) {
		return cartService.clearCart(userId);
	}

	@PutMapping("/merge-guest-cart")
	public CartDto mergeGuestCart(@RequestBody MergeCartRequest request) {
		return cartService.mergeGuestCart(request);
	}
}
