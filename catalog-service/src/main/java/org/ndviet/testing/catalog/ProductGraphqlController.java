package org.ndviet.testing.catalog;

import java.util.List;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class ProductGraphqlController {

  private final CatalogService catalogService;

  public ProductGraphqlController(CatalogService catalogService) {
    this.catalogService = catalogService;
  }

  @QueryMapping
  public List<ProductResponse> products(
      @Argument("activeOnly") Boolean activeOnly,
      @Argument("query") String query) {
    return catalogService.listProducts(activeOnly, query);
  }

  @QueryMapping
  public List<ProductResponse> lowStockProducts(
      @Argument("threshold") int threshold,
      @Argument("query") String query) {
    return catalogService.listLowStockProducts(threshold, query);
  }

  @QueryMapping
  public ProductResponse productBySku(@Argument("sku") String sku) {
    return catalogService.getProductBySku(sku);
  }

  @MutationMapping
  public ProductResponse createProduct(@Argument("input") CreateProductRequest input) {
    return catalogService.createProduct(input);
  }

  @MutationMapping
  public ProductResponse updateProduct(
      @Argument("sku") String sku,
      @Argument("input") UpdateProductRequest input) {
    return catalogService.updateProduct(sku, input);
  }

  @MutationMapping
  public ProductResponse adjustInventory(@Argument("sku") String sku, @Argument("delta") int delta) {
    return catalogService.adjustInventory(sku, delta);
  }

  @MutationMapping
  public ProductResponse setProductActivation(
      @Argument("sku") String sku,
      @Argument("active") boolean active) {
    return catalogService.setProductActivation(sku, active);
  }
}
