package com.abig.Cartify.dto.cart;

import java.math.BigDecimal;

public record CartItemResponse(
        Integer cartItemId,
        Integer productId,
        String productName,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal subtotal
) {}