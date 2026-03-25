package org.ndviet.testing.app;

import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class PlatformGraphqlController {

  @QueryMapping
  public String health() {
    return "UP";
  }
}
