package com.abig.Cartify.dto.cart;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        Integer cartId,
        List<CartItemResponse> items,
        BigDecimal totalPrice
) {}