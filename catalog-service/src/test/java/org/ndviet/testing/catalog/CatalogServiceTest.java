package org.ndviet.testing.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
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
import org.ndviet.testing.shared.BadRequestException;
import org.ndviet.testing.shared.ConflictException;

@ExtendWith(MockitoExtension.class)
class CatalogServiceTest {

  @Mock
  private ProductRepository productRepository;

  private CatalogService catalogService;

  @BeforeEach
  void setUp() {
    catalogService = new CatalogService(productRepository);
  }

  @Test
  void shouldCreateProduct() {
    CreateProductRequest request = new CreateProductRequest(
        "SKU-100",
        "Wireless Mouse",
        "Ergonomic wireless mouse",
        new BigDecimal("29.99"),
        10,
        true);

    when(productRepository.existsBySku("SKU-100")).thenReturn(false);
    when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
      Product product = invocation.getArgument(0, Product.class);
      setIdentity(product, "SKU-100");
      return product;
    });

    ProductResponse response = catalogService.createProduct(request);

    assertThat(response.sku()).isEqualTo("SKU-100");
    assertThat(response.inventoryCount()).isEqualTo(10);
    verify(productRepository).save(any(Product.class));
  }

  @Test
  void shouldRejectDuplicateSku() {
    when(productRepository.existsBySku("SKU-100")).thenReturn(true);

    assertThatThrownBy(() -> catalogService.createProduct(new CreateProductRequest(
        "SKU-100",
        "Wireless Mouse",
        "Ergonomic wireless mouse",
        new BigDecimal("29.99"),
        10,
        true)))
        .isInstanceOf(ConflictException.class);
  }

  @Test
  void shouldRejectInventoryBelowZero() {
    Product product = new Product();
    product.setSku("SKU-101");
    product.setName("Keyboard");
    product.setDescription("Mechanical keyboard");
    product.setPrice(new BigDecimal("99.99"));
    product.setInventoryCount(2);
    product.setActive(true);

    when(productRepository.findBySku("SKU-101")).thenReturn(Optional.of(product));

    assertThatThrownBy(() -> catalogService.adjustInventory("SKU-101", -3))
        .isInstanceOf(BadRequestException.class);
  }

  @Test
  void shouldListProductsOrderedByName() {
    Product second = new Product();
    second.setSku("SKU-201");
    second.setName("Zebra Pad");
    second.setDescription("Pad");
    second.setPrice(new BigDecimal("5.00"));
    second.setInventoryCount(3);
    second.setActive(true);
    setIdentity(second, "SKU-201");

    Product first = new Product();
    first.setSku("SKU-200");
    first.setName("Adapter");
    first.setDescription("USB-C adapter");
    first.setPrice(new BigDecimal("19.00"));
    first.setInventoryCount(5);
    first.setActive(true);
    setIdentity(first, "SKU-200");

    when(productRepository.findAll()).thenReturn(List.of(second, first));

    List<ProductResponse> products = catalogService.listProducts(false, null);

    assertThat(products).extracting(ProductResponse::sku).containsExactly("SKU-200", "SKU-201");
  }

  private void setIdentity(Product product, String sku) {
    try {
      var idField = Product.class.getDeclaredField("id");
      idField.setAccessible(true);
      idField.set(product, UUID.nameUUIDFromBytes(sku.getBytes()));

      var createdAtField = Product.class.getDeclaredField("createdAt");
      createdAtField.setAccessible(true);
      createdAtField.set(product, Instant.parse("2026-03-25T10:15:30Z"));

      var updatedAtField = Product.class.getDeclaredField("updatedAt");
      updatedAtField.setAccessible(true);
      updatedAtField.set(product, Instant.parse("2026-03-25T10:15:30Z"));
    } catch (ReflectiveOperationException exception) {
      throw new IllegalStateException(exception);
    }
  }
}
