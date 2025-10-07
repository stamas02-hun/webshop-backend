package org.backend.controller;

import lombok.RequiredArgsConstructor;
import org.backend.model.Cart;
import org.backend.service.CartService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public Cart getUserCart(@RequestParam Long userId) {
        return cartService.getUserCart(userId);
    }

    @PostMapping("/add")
    public Cart addProductToCart(@RequestParam Long userId, @RequestParam Long productId, @RequestParam(defaultValue = "1") Integer quantity) {
        return cartService.addProductToCart(userId, productId, quantity);
    }

    @PutMapping("/update")
    public Cart updateItemQuantity(@RequestParam Long userId, @RequestParam Long productId, @RequestParam Integer quantity) {
        return cartService.updateProductQuantity(userId, productId, quantity);
    }

    @DeleteMapping("/remove")
    public Cart removeProductFromCart(@RequestParam Long userId, @RequestParam Long productId) {
        return cartService.removeProductFromCart(userId, productId);
    }
}
