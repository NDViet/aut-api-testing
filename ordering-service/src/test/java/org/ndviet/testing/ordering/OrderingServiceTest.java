package org.ndviet.testing.ordering;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.ndviet.testing.catalog.CatalogService;
import org.ndviet.testing.catalog.Product;
import org.ndviet.testing.shared.ConflictException;
import org.ndviet.testing.shared.CustomerTier;

@ExtendWith(MockitoExtension.class)
class OrderingServiceTest {

  @Mock
  private CustomerRepository customerRepository;

  @Mock
  private PurchaseOrderRepository purchaseOrderRepository;

  @Mock
  private CatalogService catalogService;

  private OrderingService orderingService;

  @BeforeEach
  void setUp() {
    orderingService = new OrderingService(customerRepository, purchaseOrderRepository, catalogService);
  }

  @Test
  void shouldCreateCustomer() {
    when(customerRepository.existsByEmail("qa@example.com")).thenReturn(false);
    when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
      Customer customer = invocation.getArgument(0, Customer.class);
      setCustomerIdentity(customer, "qa@example.com");
      return customer;
    });

    CustomerResponse response = orderingService.createCustomer(
        new CreateCustomerRequest("qa@example.com", "QA Engineer", CustomerTier.GOLD));

    assertThat(response.email()).isEqualTo("qa@example.com");
    assertThat(response.tier()).isEqualTo(CustomerTier.GOLD);
  }

  @Test
  void shouldRejectDuplicateCustomer() {
    when(customerRepository.existsByEmail("qa@example.com")).thenReturn(true);

    assertThatThrownBy(() -> orderingService.createCustomer(
        new CreateCustomerRequest("qa@example.com", "QA Engineer", CustomerTier.GOLD)))
        .isInstanceOf(ConflictException.class);
  }

  @Test
  void shouldPlaceOrderAndCalculateTotal() {
    Customer customer = new Customer();
    customer.setEmail("qa@example.com");
    customer.setFullName("QA Engineer");
    customer.setTier(CustomerTier.STANDARD);
    setCustomerIdentity(customer, "qa@example.com");

    Product product = new Product();
    product.setSku("SKU-100");
    product.setName("Wireless Mouse");
    product.setDescription("Ergonomic wireless mouse");
    product.setPrice(new BigDecimal("29.99"));
    product.setInventoryCount(20);
    product.setActive(true);

    when(customerRepository.findByEmail("qa@example.com")).thenReturn(Optional.of(customer));
    when(catalogService.findProductEntityBySku("SKU-100")).thenReturn(product);
    when(purchaseOrderRepository.save(any(PurchaseOrder.class))).thenAnswer(invocation -> {
      PurchaseOrder order = invocation.getArgument(0, PurchaseOrder.class);
      setOrderIdentity(order);
      return order;
    });

    OrderResponse response = orderingService.placeOrder(new CreateOrderRequest(
        "qa@example.com",
        "Ship during office hours",
        List.of(new OrderLineRequest("SKU-100", 2))));

    assertThat(response.totalAmount()).isEqualByComparingTo("59.98");
    assertThat(response.items()).hasSize(1);
    assertThat(response.customer().email()).isEqualTo("qa@example.com");
  }

  private void setCustomerIdentity(Customer customer, String key) {
    try {
      var idField = Customer.class.getDeclaredField("id");
      idField.setAccessible(true);
      idField.set(customer, UUID.nameUUIDFromBytes(key.getBytes()));

      var createdAtField = Customer.class.getDeclaredField("createdAt");
      createdAtField.setAccessible(true);
      createdAtField.set(customer, Instant.parse("2026-03-25T10:15:30Z"));

      var updatedAtField = Customer.class.getDeclaredField("updatedAt");
      updatedAtField.setAccessible(true);
      updatedAtField.set(customer, Instant.parse("2026-03-25T10:15:30Z"));
    } catch (ReflectiveOperationException exception) {
      throw new IllegalStateException(exception);
    }
  }

  private void setOrderIdentity(PurchaseOrder order) {
    try {
      var idField = PurchaseOrder.class.getDeclaredField("id");
      idField.setAccessible(true);
      idField.set(order, UUID.randomUUID());

      var placedAtField = PurchaseOrder.class.getDeclaredField("placedAt");
      placedAtField.setAccessible(true);
      placedAtField.set(order, Instant.parse("2026-03-25T11:30:00Z"));
    } catch (ReflectiveOperationException exception) {
      throw new IllegalStateException(exception);
    }
  }
}
