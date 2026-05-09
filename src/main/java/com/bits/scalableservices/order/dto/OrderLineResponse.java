package com.bits.scalableservices.order.dto;

import java.math.BigDecimal;

public record OrderLineResponse(
        Long productId,
        String sku,
        String productName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal) {
}

