package org.ndviet.testing.ordering;

import java.util.List;
import org.ndviet.testing.shared.CustomerTier;
import org.ndviet.testing.shared.OrderStatus;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class OrderingGraphqlController {

  private final OrderingService orderingService;

  public OrderingGraphqlController(OrderingService orderingService) {
    this.orderingService = orderingService;
  }

  @QueryMapping
  public List<CustomerResponse> customers(
      @Argument("tier") CustomerTier tier,
      @Argument("query") String query) {
    return orderingService.listCustomers(tier, query);
  }

  @QueryMapping
  public CustomerResponse customerByEmail(@Argument("email") String email) {
    return orderingService.getCustomerByEmail(email);
  }

  @QueryMapping
  public List<OrderResponse> orders(
      @Argument("status") OrderStatus status,
      @Argument("customerEmail") String customerEmail) {
    return orderingService.listOrders(status, customerEmail);
  }

  @QueryMapping
  public OrderResponse orderByNumber(@Argument("orderNumber") String orderNumber) {
    return orderingService.getOrderByNumber(orderNumber);
  }

  @MutationMapping
  public CustomerResponse createCustomer(@Argument("input") CreateCustomerRequest input) {
    return orderingService.createCustomer(input);
  }

  @MutationMapping
  public CustomerResponse updateCustomerTier(
      @Argument("email") String email,
      @Argument("tier") CustomerTier tier) {
    return orderingService.updateCustomerTier(email, tier);
  }

  @MutationMapping
  public OrderResponse placeOrder(@Argument("input") CreateOrderRequest input) {
    return orderingService.placeOrder(input);
  }

  @MutationMapping
  public OrderResponse cancelOrder(
      @Argument("orderNumber") String orderNumber,
      @Argument("reason") String reason) {
    return orderingService.cancelOrder(orderNumber, reason);
  }
}
