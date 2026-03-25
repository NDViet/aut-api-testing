package org.ndviet.testing.ordering;

import java.time.Instant;
import java.util.UUID;
import org.ndviet.testing.shared.CustomerTier;

public record CustomerResponse(
    UUID id,
    String email,
    String fullName,
    CustomerTier tier,
    Instant createdAt,
    Instant updatedAt) {

  public static CustomerResponse from(Customer customer) {
    return new CustomerResponse(
        customer.getId(),
        customer.getEmail(),
        customer.getFullName(),
        customer.getTier(),
        customer.getCreatedAt(),
        customer.getUpdatedAt());
  }

  public UUID getId() {
    return id;
  }

  public String getEmail() {
    return email;
  }

  public String getFullName() {
    return fullName;
  }

  public CustomerTier getTier() {
    return tier;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }
}
