package com.store.catalog.product.dto;

import com.store.catalog.product.Product;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(Long id, String title, BigDecimal price, String description,
                              String category, String image, Instant createdAt, Instant updatedAt) {

    public static ProductResponse of(Product p) {
        return new ProductResponse(p.getId(), p.getTitle(), p.getPrice(), p.getDescription(),
                p.getCategory(), p.getImage(), p.getCreatedAt(), p.getUpdatedAt());
    }
}
