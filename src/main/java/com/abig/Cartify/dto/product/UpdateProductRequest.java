package com.abig.Cartify.dto.product;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateProductRequest(
        @NotNull(message = "Name of the product cannot be null")
        @NotEmpty(message = "Name of the product cannot be empty")
        String name,

        @NotNull(message = "Description cannot be null")
        @NotEmpty(message = "Description can not be empty")
        @Size(max = 255, message = "The max size for product description is 255 characters")
        String description,


        @Positive(message = "Price must be greater than zero")
        Integer price,

        @Positive(message = "Quantity must be greater than zero")
        Integer quantity

) {
}
