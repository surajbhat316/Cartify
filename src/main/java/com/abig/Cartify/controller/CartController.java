package com.abig.Cartify.controller;

import com.abig.Cartify.dto.cart.*;
import com.abig.Cartify.exception.ProductNotFoundException;
import com.abig.Cartify.model.User;
import com.abig.Cartify.service.CartService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse getCart(@AuthenticationPrincipal User user) {
        return cartService.getUserCart(user);
    }

    @PostMapping("/items")
    public CartResponse addItem(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AddToCartRequest request
    ) throws ProductNotFoundException {
        return cartService.addItem(user, request);
    }

    @PatchMapping("/items/{productId}")
    public CartResponse updateQuantity(
            @AuthenticationPrincipal User user,
            @PathVariable Integer productId,
            @Valid @RequestBody UpdateCartItemRequest request
    ) throws ProductNotFoundException {
        return cartService.updateItemQuantity(user, productId, request);
    }

    @DeleteMapping("/items/{productId}")
    public CartResponse removeItem(
            @AuthenticationPrincipal User user,
            @PathVariable Integer productId
    ) throws ProductNotFoundException {
        return cartService.removeItem(user, productId);
    }

    @DeleteMapping
    public CartResponse clearCart(@AuthenticationPrincipal User user) {
        return cartService.clearCart(user);
    }
}