package org.ndviet.testing.ordering;

import jakarta.validation.Valid;
import java.util.List;
import org.ndviet.testing.shared.OrderStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

  private final OrderingService orderingService;

  public OrderController(OrderingService orderingService) {
    this.orderingService = orderingService;
  }

  @GetMapping
  public List<OrderResponse> listOrders(
      @RequestParam(name = "status", required = false) OrderStatus status,
      @RequestParam(name = "customerEmail", required = false) String customerEmail) {
    return orderingService.listOrders(status, customerEmail);
  }

  @GetMapping("/{orderNumber}")
  public OrderResponse getOrder(@PathVariable("orderNumber") String orderNumber) {
    return orderingService.getOrderByNumber(orderNumber);
  }

  @PostMapping
  public OrderResponse createOrder(@Valid @RequestBody CreateOrderRequest request) {
    return orderingService.placeOrder(request);
  }

  @PatchMapping("/{orderNumber}/cancel")
  public OrderResponse cancelOrder(
      @PathVariable("orderNumber") String orderNumber,
      @RequestBody(required = false) CancelOrderRequest request) {
    return orderingService.cancelOrder(orderNumber, request == null ? null : request.reason());
  }
}
