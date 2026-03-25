package org.ndviet.testing.catalog;

import jakarta.validation.constraints.NotNull;

public record InventoryAdjustmentRequest(
    @NotNull(message = "delta is required") Integer delta) {
}
