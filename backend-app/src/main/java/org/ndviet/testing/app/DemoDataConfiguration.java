package org.ndviet.testing.app;

import java.math.BigDecimal;
import org.ndviet.testing.catalog.CatalogService;
import org.ndviet.testing.catalog.CreateProductRequest;
import org.ndviet.testing.catalog.ProductRepository;
import org.ndviet.testing.ordering.CreateCustomerRequest;
import org.ndviet.testing.ordering.CustomerRepository;
import org.ndviet.testing.ordering.OrderingService;
import org.ndviet.testing.shared.CustomerTier;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoDataConfiguration {

  @Bean
  ApplicationRunner demoDataLoader(
      ProductRepository productRepository,
      CustomerRepository customerRepository,
      CatalogService catalogService,
      OrderingService orderingService) {
    return args -> {
      if (productRepository.count() == 0) {
        catalogService.createProduct(new CreateProductRequest(
            "SKU-100",
            "Wireless Mouse",
            "Ergonomic wireless mouse with silent clicks",
            new BigDecimal("29.99"),
            25,
            true));
        catalogService.createProduct(new CreateProductRequest(
            "SKU-200",
            "Mechanical Keyboard",
            "Hot-swappable mechanical keyboard with RGB lighting",
            new BigDecimal("119.00"),
            15,
            true));
        catalogService.createProduct(new CreateProductRequest(
            "SKU-300",
            "USB-C Dock",
            "Docking station for external displays and wired network",
            new BigDecimal("149.50"),
            8,
            true));
      }

      if (customerRepository.count() == 0) {
        orderingService.createCustomer(new CreateCustomerRequest(
            "alice@example.com",
            "Alice Nguyen",
            CustomerTier.GOLD));
        orderingService.createCustomer(new CreateCustomerRequest(
            "bob@example.com",
            "Bob Tran",
            CustomerTier.STANDARD));
      }
    };
  }
}
