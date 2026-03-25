package org.ndviet.testing.ordering;

import jakarta.validation.constraints.NotNull;
import org.ndviet.testing.shared.CustomerTier;

public record CustomerTierUpdateRequest(
    @NotNull(message = "tier is required") CustomerTier tier) {
}
