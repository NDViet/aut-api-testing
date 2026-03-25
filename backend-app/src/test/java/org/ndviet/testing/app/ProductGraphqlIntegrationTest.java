package org.ndviet.testing.app;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ProductGraphqlIntegrationTest {

  private static final String BEARER_TOKEN = "local-api-token";

  @Autowired
  private MockMvc mockMvc;

  @Test
  void shouldRequireBearerTokenForGraphql() throws Exception {
    mockMvc.perform(post("/graphql")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "query": "query($sku: String!) { productBySku(sku: $sku) { sku } }",
                  "variables": {
                    "sku": "SKU-100"
                  }
                }
                """))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.errorCode").value("missing_bearer_token"));
  }

  @Test
  void shouldQuerySeededProductBySku() throws Exception {
    mockMvc.perform(post("/graphql")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + BEARER_TOKEN)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "query": "query($sku: String!) { productBySku(sku: $sku) { sku name inventoryCount } }",
                  "variables": {
                    "sku": "SKU-100"
                  }
                }
                """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.productBySku.sku").value("SKU-100"));
  }
}
