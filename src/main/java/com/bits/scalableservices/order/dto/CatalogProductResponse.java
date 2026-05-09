package com.bits.scalableservices.order.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record CatalogProductResponse(
        Long id,
        String sku,
        String name,
        String description,
        BigDecimal price,
        Integer quantityAvailable,
        String category,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}

