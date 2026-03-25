package org.ndviet.testing.ordering;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.ndviet.testing.shared.OrderStatus;

public record OrderResponse(
    UUID id,
    String orderNumber,
    CustomerResponse customer,
    OrderStatus status,
    BigDecimal totalAmount,
    String notes,
    Instant placedAt,
    List<OrderLineResponse> items) {

  public static OrderResponse from(PurchaseOrder order) {
    return new OrderResponse(
        order.getId(),
        order.getOrderNumber(),
        CustomerResponse.from(order.getCustomer()),
        order.getStatus(),
        order.getTotalAmount(),
        order.getNotes(),
        order.getPlacedAt(),
        order.getItems().stream().map(OrderLineResponse::from).toList());
  }

  public UUID getId() {
    return id;
  }

  public String getOrderNumber() {
    return orderNumber;
  }

  public CustomerResponse getCustomer() {
    return customer;
  }

  public OrderStatus getStatus() {
    return status;
  }

  public BigDecimal getTotalAmount() {
    return totalAmount;
  }

  public String getNotes() {
    return notes;
  }

  public Instant getPlacedAt() {
    return placedAt;
  }

  public List<OrderLineResponse> getItems() {
    return items;
  }
}
