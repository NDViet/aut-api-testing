package org.ndviet.testing.catalog;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreateProductRequest(
    @NotBlank(message = "sku is required") String sku,
    @NotBlank(message = "name is required") String name,
    @NotBlank(message = "description is required") String description,
    @NotNull(message = "price is required")
    @DecimalMin(value = "0.01", message = "price must be positive")
    BigDecimal price,
    @Min(value = 0, message = "inventoryCount must be non-negative") int inventoryCount,
    boolean active) {
}
