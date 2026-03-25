package org.ndviet.testing.ordering;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.ndviet.testing.shared.OrderStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, UUID> {

  @EntityGraph(attributePaths = {"customer", "items"})
  Optional<PurchaseOrder> findByOrderNumber(String orderNumber);

  @EntityGraph(attributePaths = {"customer", "items"})
  List<PurchaseOrder> findAllByStatusOrderByPlacedAtDesc(OrderStatus status);

  @EntityGraph(attributePaths = {"customer", "items"})
  List<PurchaseOrder> findAllByOrderByPlacedAtDesc();
}
