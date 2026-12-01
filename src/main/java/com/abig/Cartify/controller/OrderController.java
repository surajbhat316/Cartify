package com.abig.Cartify.controller;

import com.abig.Cartify.dto.order.OrderResponse;
import com.abig.Cartify.dto.order.PlaceOrderRequest;
import com.abig.Cartify.model.User;
import com.abig.Cartify.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public OrderResponse placeOrder(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody PlaceOrderRequest request
    ) {
        return orderService.placeOrder(user, request);
    }

    @GetMapping
    public List<OrderResponse> getMyOrders(@AuthenticationPrincipal User user) {
        return orderService.getMyOrders(user);
    }
}