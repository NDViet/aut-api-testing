package org.ndviet.testing.ordering;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import org.ndviet.testing.catalog.CatalogService;
import org.ndviet.testing.catalog.Product;
import org.ndviet.testing.shared.ConflictException;
import org.ndviet.testing.shared.CustomerTier;
import org.ndviet.testing.shared.NotFoundException;
import org.ndviet.testing.shared.OrderStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OrderingService {

  private static final DateTimeFormatter ORDER_DATE = DateTimeFormatter.ofPattern("yyyyMMdd", Locale.US)
      .withZone(ZoneOffset.UTC);

  private final CustomerRepository customerRepository;
  private final PurchaseOrderRepository purchaseOrderRepository;
  private final CatalogService catalogService;

  public OrderingService(
      CustomerRepository customerRepository,
      PurchaseOrderRepository purchaseOrderRepository,
      CatalogService catalogService) {
    this.customerRepository = customerRepository;
    this.purchaseOrderRepository = purchaseOrderRepository;
    this.catalogService = catalogService;
  }

  @Transactional(readOnly = true)
  public List<CustomerResponse> listCustomers(CustomerTier tier, String query) {
    return customerRepository.findAll()
        .stream()
        .filter(customer -> tier == null || customer.getTier() == tier)
        .filter(customer -> matchesCustomerQuery(customer, query))
        .sorted((left, right) -> left.getEmail().compareToIgnoreCase(right.getEmail()))
        .map(CustomerResponse::from)
        .toList();
  }

  @Transactional(readOnly = true)
  public CustomerResponse getCustomerByEmail(String email) {
    return CustomerResponse.from(findCustomerEntityByEmail(email));
  }

  public CustomerResponse createCustomer(CreateCustomerRequest request) {
    String normalizedEmail = normalizeEmail(request.email());
    if (customerRepository.existsByEmail(normalizedEmail)) {
      throw new ConflictException("customer_exists", "Customer with email %s already exists".formatted(normalizedEmail));
    }

    Customer customer = new Customer();
    customer.setEmail(normalizedEmail);
    customer.setFullName(request.fullName().trim());
    customer.setTier(request.tier());

    return CustomerResponse.from(customerRepository.save(customer));
  }

  public CustomerResponse updateCustomerTier(String email, CustomerTier tier) {
    Customer customer = findCustomerEntityByEmail(email);
    customer.setTier(tier);
    return CustomerResponse.from(customerRepository.save(customer));
  }

  @Transactional(readOnly = true)
  public List<OrderResponse> listOrders(OrderStatus status, String customerEmail) {
    List<PurchaseOrder> orders = status == null
        ? purchaseOrderRepository.findAllByOrderByPlacedAtDesc()
        : purchaseOrderRepository.findAllByStatusOrderByPlacedAtDesc(status);

    String normalizedEmail = customerEmail == null || customerEmail.isBlank()
        ? null
        : normalizeEmail(customerEmail);

    return orders.stream()
        .filter(order -> normalizedEmail == null || order.getCustomer().getEmail().equalsIgnoreCase(normalizedEmail))
        .map(OrderResponse::from)
        .toList();
  }

  @Transactional(readOnly = true)
  public OrderResponse getOrderByNumber(String orderNumber) {
    PurchaseOrder order = purchaseOrderRepository.findByOrderNumber(orderNumber)
        .orElseThrow(() -> new NotFoundException("order_not_found", "Order %s was not found".formatted(orderNumber)));

    return OrderResponse.from(order);
  }

  public OrderResponse placeOrder(CreateOrderRequest request) {
    Customer customer = findCustomerEntityByEmail(request.customerEmail());

    PurchaseOrder order = new PurchaseOrder();
    order.setOrderNumber(generateOrderNumber());
    order.setCustomer(customer);
    order.setStatus(OrderStatus.CREATED);
    order.setNotes(request.notes() == null ? null : request.notes().trim());

    BigDecimal total = BigDecimal.ZERO;
    for (OrderLineRequest itemRequest : request.items()) {
      Product product = catalogService.findProductEntityBySku(itemRequest.sku().trim().toUpperCase(Locale.US));
      catalogService.adjustInventory(product.getSku(), -itemRequest.quantity());

      PurchaseOrderItem item = new PurchaseOrderItem();
      item.setProductSku(product.getSku());
      item.setProductName(product.getName());
      item.setQuantity(itemRequest.quantity());
      item.setUnitPrice(product.getPrice());

      BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.quantity()));
      item.setLineTotal(lineTotal);
      order.addItem(item);

      total = total.add(lineTotal);
    }

    order.setTotalAmount(total);
    order.setStatus(OrderStatus.CONFIRMED);

    return OrderResponse.from(purchaseOrderRepository.save(order));
  }

  public OrderResponse cancelOrder(String orderNumber, String reason) {
    PurchaseOrder order = purchaseOrderRepository.findByOrderNumber(orderNumber)
        .orElseThrow(() -> new NotFoundException("order_not_found", "Order %s was not found".formatted(orderNumber)));

    if (order.getStatus() == OrderStatus.CANCELLED) {
      throw new ConflictException("order_already_cancelled", "Order %s is already cancelled".formatted(orderNumber));
    }

    for (PurchaseOrderItem item : order.getItems()) {
      catalogService.adjustInventory(item.getProductSku(), item.getQuantity());
    }

    order.setStatus(OrderStatus.CANCELLED);
    if (reason != null && !reason.isBlank()) {
      String existingNotes = order.getNotes();
      String cancellationNote = "Cancelled: " + reason.trim();
      order.setNotes(existingNotes == null || existingNotes.isBlank()
          ? cancellationNote
          : existingNotes + " | " + cancellationNote);
    }

    return OrderResponse.from(purchaseOrderRepository.save(order));
  }

  private String generateOrderNumber() {
    return "ORD-%s-%s".formatted(
        ORDER_DATE.format(Instant.now()),
        UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.US));
  }

  private Customer findCustomerEntityByEmail(String email) {
    String normalizedEmail = normalizeEmail(email);
    return customerRepository.findByEmail(normalizedEmail)
        .orElseThrow(() -> new NotFoundException(
            "customer_not_found",
            "Customer with email %s was not found".formatted(email)));
  }

  private String normalizeEmail(String email) {
    return email.trim().toLowerCase(Locale.US);
  }

  private boolean matchesCustomerQuery(Customer customer, String query) {
    if (query == null || query.isBlank()) {
      return true;
    }

    String normalizedQuery = query.trim().toLowerCase(Locale.US);
    return List.of(customer.getEmail(), customer.getFullName(), Objects.toString(customer.getTier(), ""))
        .stream()
        .map(value -> value.toLowerCase(Locale.US))
        .anyMatch(value -> value.contains(normalizedQuery));
  }
}
