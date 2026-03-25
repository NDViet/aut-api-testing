package org.ndviet.testing.catalog;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.ndviet.testing.shared.BadRequestException;
import org.ndviet.testing.shared.ConflictException;
import org.ndviet.testing.shared.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CatalogService {

  private final ProductRepository productRepository;

  public CatalogService(ProductRepository productRepository) {
    this.productRepository = productRepository;
  }

  @Transactional(readOnly = true)
  public List<ProductResponse> listProducts(Boolean activeOnly, String query) {
    List<Product> products = Boolean.TRUE.equals(activeOnly)
        ? productRepository.findAllByActiveTrueOrderByNameAsc()
        : productRepository.findAll()
            .stream()
            .sorted((left, right) -> left.getName().compareToIgnoreCase(right.getName()))
            .toList();

    return products.stream()
        .filter(product -> matchesQuery(product, query))
        .map(ProductResponse::from)
        .toList();
  }

  @Transactional(readOnly = true)
  public List<ProductResponse> listLowStockProducts(int threshold, String query) {
    if (threshold < 0) {
      throw new BadRequestException("invalid_threshold", "threshold must be non-negative");
    }

    return productRepository.findAllByInventoryCountLessThanEqualOrderByInventoryCountAscNameAsc(threshold)
        .stream()
        .filter(product -> matchesQuery(product, query))
        .map(ProductResponse::from)
        .toList();
  }

  @Transactional(readOnly = true)
  public ProductResponse getProductBySku(String sku) {
    return ProductResponse.from(findProductEntityBySku(sku));
  }

  @Transactional(readOnly = true)
  public Product findProductEntityBySku(String sku) {
    String normalizedSku = sku.trim().toUpperCase(Locale.US);
    return productRepository.findBySku(normalizedSku)
        .orElseThrow(() -> new NotFoundException("product_not_found", "Product with SKU %s was not found".formatted(sku)));
  }

  public ProductResponse createProduct(CreateProductRequest request) {
    String normalizedSku = normalizeSku(request.sku());
    if (productRepository.existsBySku(normalizedSku)) {
      throw new ConflictException("product_exists", "Product with SKU %s already exists".formatted(normalizedSku));
    }

    Product product = new Product();
    product.setSku(normalizedSku);
    product.setName(request.name().trim());
    product.setDescription(request.description().trim());
    product.setPrice(request.price());
    product.setInventoryCount(request.inventoryCount());
    product.setActive(request.active());

    return ProductResponse.from(productRepository.save(product));
  }

  public ProductResponse updateProduct(String sku, UpdateProductRequest request) {
    Product product = findProductEntityBySku(sku);
    product.setName(request.name().trim());
    product.setDescription(request.description().trim());
    product.setPrice(request.price());
    product.setActive(request.active());
    return ProductResponse.from(productRepository.save(product));
  }

  public ProductResponse setProductActivation(String sku, boolean active) {
    Product product = findProductEntityBySku(sku);
    product.setActive(active);
    return ProductResponse.from(productRepository.save(product));
  }

  public ProductResponse adjustInventory(String sku, int delta) {
    String normalizedSku = normalizeSku(sku);
    Product product = findProductEntityBySku(normalizedSku);
    int updatedInventory = product.getInventoryCount() + delta;

    if (updatedInventory < 0) {
      throw new BadRequestException(
          "inventory_below_zero",
          "Inventory update would move SKU %s below zero".formatted(normalizedSku));
    }

    product.setInventoryCount(updatedInventory);
    return ProductResponse.from(productRepository.save(product));
  }

  private String normalizeSku(String sku) {
    return sku.trim().toUpperCase(Locale.US);
  }

  private boolean matchesQuery(Product product, String query) {
    if (query == null || query.isBlank()) {
      return true;
    }

    String normalizedQuery = query.trim().toLowerCase(Locale.US);
    return List.of(product.getSku(), product.getName(), Objects.toString(product.getDescription(), ""))
        .stream()
        .map(value -> value.toLowerCase(Locale.US))
        .anyMatch(value -> value.contains(normalizedQuery));
  }
}
