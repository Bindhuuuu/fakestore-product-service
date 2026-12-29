package com.store.catalog.product.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;

public record ProductRequest(

        @NotBlank(message = "title must not be blank")
        @Size(min = 3, max = 200, message = "title must be 3 to 200 characters")
        String title,

        @NotNull(message = "price is required")
        @Positive(message = "price must be greater than zero")
        @Digits(integer = 8, fraction = 2, message = "price allows 8 digits and 2 decimal places")
        BigDecimal price,

        @Size(max = 2000, message = "description must not exceed 2000 characters")
        String description,

        @NotBlank(message = "category must not be blank")
        @Size(max = 100, message = "category must not exceed 100 characters")
        String category,

        @URL(message = "image must be a valid URL")
        @Size(max = 500, message = "image must not exceed 500 characters")
        String image
) {
}
