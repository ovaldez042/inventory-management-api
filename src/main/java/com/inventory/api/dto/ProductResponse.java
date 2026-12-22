package com.inventory.api.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
    Long id,
    String name,
    String sku,
    BigDecimal price,
    Integer stock,
    CategoryResponse category,
    Instant createdAt,
    Instant updatedAt
) {
}