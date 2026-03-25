package org.ndviet.testing.app;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

@SpringBootTest
class ApplicationContextTest {

  private final ApplicationContext applicationContext;

  @Autowired
  ApplicationContextTest(ApplicationContext applicationContext) {
    this.applicationContext = applicationContext;
  }

  @Test
  void contextLoads() {
    assertThat(applicationContext).isNotNull();
  }
}
