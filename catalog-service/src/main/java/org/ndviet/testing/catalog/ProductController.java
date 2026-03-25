package org.ndviet.testing.catalog;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

  private final CatalogService catalogService;

  public ProductController(CatalogService catalogService) {
    this.catalogService = catalogService;
  }

  @GetMapping
  public List<ProductResponse> listProducts(
      @RequestParam(name = "activeOnly", required = false) Boolean activeOnly,
      @RequestParam(name = "query", required = false) String query) {
    return catalogService.listProducts(activeOnly, query);
  }

  @GetMapping("/low-stock")
  public List<ProductResponse> listLowStockProducts(
      @RequestParam(name = "threshold") int threshold,
      @RequestParam(name = "query", required = false) String query) {
    return catalogService.listLowStockProducts(threshold, query);
  }

  @GetMapping("/{sku}")
  public ProductResponse getProduct(@PathVariable("sku") String sku) {
    return catalogService.getProductBySku(sku);
  }

  @PostMapping
  public ProductResponse createProduct(@Valid @RequestBody CreateProductRequest request) {
    return catalogService.createProduct(request);
  }

  @PutMapping("/{sku}")
  public ProductResponse updateProduct(
      @PathVariable("sku") String sku,
      @Valid @RequestBody UpdateProductRequest request) {
    return catalogService.updateProduct(sku, request);
  }

  @PatchMapping("/{sku}/inventory")
  public ProductResponse adjustInventory(
      @PathVariable("sku") String sku,
      @Valid @RequestBody InventoryAdjustmentRequest request) {
    return catalogService.adjustInventory(sku, request.delta());
  }

  @PatchMapping("/{sku}/activation")
  public ProductResponse setProductActivation(
      @PathVariable("sku") String sku,
      @Valid @RequestBody ProductActivationRequest request) {
    return catalogService.setProductActivation(sku, request.active());
  }
}
