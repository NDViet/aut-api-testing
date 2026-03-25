package org.ndviet.testing.app;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "org.ndviet.testing")
@EntityScan(basePackages = "org.ndviet.testing")
@EnableJpaRepositories(basePackages = "org.ndviet.testing")
@EnableConfigurationProperties(ApplicationSecurityProperties.class)
public class DemoApiTestingApplication {

  public static void main(String[] args) {
    SpringApplication.run(DemoApiTestingApplication.class, args);
  }
}
