package org.ndviet.testing.smoke;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.Assumptions;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ApiSmokeTest {

  private String baseUrl;
  private String bearerToken;

  @BeforeAll
  void setUp() {
    baseUrl = System.getProperty("smoke.baseUrl", "http://localhost:8080");
    bearerToken = System.getProperty("smoke.bearerToken", "local-api-token");
    Assumptions.assumeTrue(isReachable(baseUrl + "/actuator/health"), "Backend is not reachable for smoke tests");
    RestAssured.baseURI = baseUrl;
    RestAssured.requestSpecification = new RequestSpecBuilder()
        .addHeader("Authorization", "Bearer " + bearerToken)
        .build();
  }

  @Test
  void shouldCreateProductAndQueryItViaGraphql() {
    String sku = "SKU-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

    given()
        .contentType(ContentType.JSON)
        .body(Map.of(
            "sku", sku,
            "name", "Smoke Test Product",
            "description", "Created during smoke testing",
            "price", 42.50,
            "inventoryCount", 12,
            "active", true))
        .when()
        .post("/api/v1/products")
        .then()
        .statusCode(200)
        .body("sku", equalTo(sku))
        .body("id", notNullValue());

    given()
        .contentType(ContentType.JSON)
        .body(Map.of(
            "query", "query($sku:String!){ productBySku(sku:$sku){ sku name inventoryCount } }",
            "variables", Map.of("sku", sku)))
        .when()
        .post("/graphql")
        .then()
        .statusCode(200)
        .body("data.productBySku.sku", equalTo(sku))
        .body("data.productBySku.inventoryCount", equalTo(12));
  }

  @Test
  void shouldCreateCustomerAndPlaceOrder() {
    String suffix = UUID.randomUUID().toString().substring(0, 8);
    String email = "smoke-" + suffix + "@example.com";

    given()
        .contentType(ContentType.JSON)
        .body(Map.of(
            "email", email,
            "fullName", "Smoke Test Customer",
            "tier", "STANDARD"))
        .when()
        .post("/api/v1/customers")
        .then()
        .statusCode(200)
        .body("email", equalTo(email));

    given()
        .contentType(ContentType.JSON)
        .body(Map.of(
            "customerEmail", email,
            "notes", "Created by smoke suite",
            "items", java.util.List.of(Map.of("sku", "SKU-100", "quantity", 1))))
        .when()
        .post("/api/v1/orders")
        .then()
        .statusCode(200)
        .body("orderNumber", notNullValue())
        .body("status", equalTo("CONFIRMED"))
        .body("items[0].productSku", equalTo("SKU-100"));
  }

  private boolean isReachable(String target) {
    try {
      HttpURLConnection connection = (HttpURLConnection) URI.create(target).toURL().openConnection();
      connection.setConnectTimeout((int) Duration.ofSeconds(2).toMillis());
      connection.setReadTimeout((int) Duration.ofSeconds(2).toMillis());
      connection.setRequestMethod("GET");
      return connection.getResponseCode() < 500;
    } catch (IOException exception) {
      return false;
    }
  }
}
