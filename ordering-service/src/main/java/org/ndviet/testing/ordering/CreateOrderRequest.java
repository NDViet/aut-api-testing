package org.ndviet.testing.ordering;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record CreateOrderRequest(
    @NotBlank(message = "customerEmail is required") String customerEmail,
    String notes,
    @Valid @NotEmpty(message = "items are required") List<OrderLineRequest> items) {
}
