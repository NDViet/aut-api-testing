package org.ndviet.testing.ordering;

import java.math.BigDecimal;

public record OrderLineResponse(
    String productSku,
    String productName,
    int quantity,
    BigDecimal unitPrice,
    BigDecimal lineTotal) {

  public static OrderLineResponse from(PurchaseOrderItem item) {
    return new OrderLineResponse(
        item.getProductSku(),
        item.getProductName(),
        item.getQuantity(),
        item.getUnitPrice(),
        item.getLineTotal());
  }

  public String getProductSku() {
    return productSku;
  }

  public String getProductName() {
    return productName;
  }

  public int getQuantity() {
    return quantity;
  }

  public BigDecimal getUnitPrice() {
    return unitPrice;
  }

  public BigDecimal getLineTotal() {
    return lineTotal;
  }
}
