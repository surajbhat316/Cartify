package com.abig.Cartify.dto.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Integer orderId,
        String shippingAddress,
        BigDecimal totalAmount,
        Instant createdAt,
        List<OrderItemResponse> items
) {}