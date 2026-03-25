package org.ndviet.testing.ordering;

import jakarta.validation.Valid;
import java.util.List;
import org.ndviet.testing.shared.CustomerTier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

  private final OrderingService orderingService;

  public CustomerController(OrderingService orderingService) {
    this.orderingService = orderingService;
  }

  @GetMapping
  public List<CustomerResponse> listCustomers(
      @RequestParam(name = "tier", required = false) CustomerTier tier,
      @RequestParam(name = "query", required = false) String query) {
    return orderingService.listCustomers(tier, query);
  }

  @GetMapping("/{email}")
  public CustomerResponse getCustomer(@PathVariable("email") String email) {
    return orderingService.getCustomerByEmail(email);
  }

  @PostMapping
  public CustomerResponse createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
    return orderingService.createCustomer(request);
  }

  @PatchMapping("/{email}/tier")
  public CustomerResponse updateCustomerTier(
      @PathVariable("email") String email,
      @Valid @RequestBody CustomerTierUpdateRequest request) {
    return orderingService.updateCustomerTier(email, request.tier());
  }
}
