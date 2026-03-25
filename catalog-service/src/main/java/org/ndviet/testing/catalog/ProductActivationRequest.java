package org.ndviet.testing.catalog;

import jakarta.validation.constraints.NotNull;

public record ProductActivationRequest(
    @NotNull(message = "active is required") Boolean active) {
}
