package com.abig.Cartify.service;

import com.abig.Cartify.dto.cart.*;
import com.abig.Cartify.exception.ProductNotFoundException;
import com.abig.Cartify.model.Cart;
import com.abig.Cartify.model.CartItem;
import com.abig.Cartify.model.Product;
import com.abig.Cartify.model.User;
import com.abig.Cartify.repository.CartRepository;
import com.abig.Cartify.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Cart getOrCreateCart(User user) {
        return cartRepository.findByUser(user).orElseGet(() -> {
            Cart newCart = new Cart();
            newCart.setUser(user);
            return cartRepository.save(newCart);
        });
    }

    @Transactional(readOnly = true)
    public CartResponse getUserCart(User user) {
        return cartRepository.findByUser(user)
                .map(this::mapToResponse)
                .orElseGet(() -> new CartResponse(null, List.of(), BigDecimal.ZERO));
    }

    @Transactional
    public CartResponse addItem(User user, AddToCartRequest request) throws ProductNotFoundException {
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + request.productId()));

        Cart cart = getOrCreateCart(user);

        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getProductId() == product.getProductId())
                .findFirst()
                .orElse(null);

        int newQuantity = (existingItem != null ? existingItem.getQuantity() : 0) + request.quantity();
        if (product.getQuantity() < newQuantity) {
            throw new IllegalArgumentException(
                    "Insufficient stock for " + product.getName() + ". Available: " + product.getQuantity()
            );
        }

        if (existingItem != null) {
            existingItem.setQuantity(newQuantity);
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(request.quantity());
            cart.getItems().add(newItem);
        }

        cart.recalculateTotal();
        return mapToResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse updateItemQuantity(User user, Integer productId, UpdateCartItemRequest request) throws ProductNotFoundException {
        Cart cart = getOrCreateCart(user);

        CartItem item = cart.getItems().stream()
                .filter(ci -> ci.getProduct().getProductId() == productId)
                .findFirst()
                .orElseThrow(() -> new ProductNotFoundException("Product not found in cart with id: " + productId));

        if (request.quantity() == 0) {
            cart.getItems().remove(item);
        } else {
            if (item.getProduct().getQuantity() < request.quantity()) {
                throw new IllegalArgumentException("Insufficient stock. Available: " + item.getProduct().getQuantity());
            }
            item.setQuantity(request.quantity());
        }

        cart.recalculateTotal();
        return mapToResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse removeItem(User user, Integer productId) throws ProductNotFoundException {
        Cart cart = getOrCreateCart(user);
        boolean removed = cart.getItems().removeIf(ci -> ci.getProduct().getProductId() == productId);
        if (!removed) {
            throw new ProductNotFoundException("Product not found in cart with id: " + productId);
        }
        cart.recalculateTotal();
        return mapToResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse clearCart(User user) {
        Cart cart = getOrCreateCart(user);
        cart.getItems().clear();
        cart.setTotalPrice(BigDecimal.ZERO);
        return mapToResponse(cartRepository.save(cart));
    }

    private CartResponse mapToResponse(Cart cart) {
        List<CartItemResponse> itemResponses = cart.getItems().stream()
                .map(item -> {
                    BigDecimal price = BigDecimal.valueOf(item.getProduct().getPrice());
                    BigDecimal subtotal = price.multiply(BigDecimal.valueOf(item.getQuantity()));
                    return new CartItemResponse(
                            item.getCartItemId(),
                            item.getProduct().getProductId(),
                            item.getProduct().getName(),
                            price,
                            item.getQuantity(),
                            subtotal
                    );
                })
                .toList();

        return new CartResponse(cart.getCartId(), itemResponses, cart.getTotalPrice());
    }
}