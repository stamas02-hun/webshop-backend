package org.backend.controller;

import lombok.RequiredArgsConstructor;
import org.backend.payload.request.MergeCartRequest;
import org.backend.payload.response.CartDto;
import org.backend.service.CartService;
import org.backend.service.UserDetailsImpl;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public CartDto getUserCart(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return cartService.getUserCart(userDetails.getId());
    }

    @PostMapping("/add")
    public CartDto addProductToCart(@RequestParam Long productId, @RequestParam(defaultValue = "1") Integer quantity, Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return cartService.addProductToCart(userDetails.getId(), productId, quantity);
    }

    @DeleteMapping("/remove")
    public CartDto removeProductFromCart(@RequestParam Long productId, Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return cartService.removeProductFromCart(userDetails.getId(), productId);
    }

	@DeleteMapping("/clear")
	public CartDto clearCart(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
		return cartService.clearCart(userDetails.getId());
	}

	@PutMapping("/merge-guest-cart")
	public CartDto mergeGuestCart(@RequestBody MergeCartRequest request, Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
		return cartService.mergeGuestCart(request, userDetails.getId());
	}
}
