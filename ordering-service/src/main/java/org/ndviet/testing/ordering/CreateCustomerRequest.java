package org.ndviet.testing.ordering;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.ndviet.testing.shared.CustomerTier;

public record CreateCustomerRequest(
    @NotBlank(message = "email is required")
    @Email(message = "email must be valid")
    String email,
    @NotBlank(message = "fullName is required") String fullName,
    @NotNull(message = "tier is required") CustomerTier tier) {
}
