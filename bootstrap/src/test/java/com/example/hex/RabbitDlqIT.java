package com.example.hex;

//import okhttp3.mockwebserver.MockResponse;
//import okhttp3.mockwebserver.MockWebServer;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;

@Testcontainers
@SpringBootTest
class RabbitDlqIT {
//
//  @Container
//  static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
//      .withDatabaseName("hex_demo")
//      .withUsername("postgres")
//      .withPassword("postgres");
//
//  @Container
//  static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:3.13-management-alpine");
//
//  static MockWebServer pricingServer;
//
//  @DynamicPropertySource
//  static void props(DynamicPropertyRegistry r) throws Exception {
//    r.add("spring.datasource.url", postgres::getJdbcUrl);
//    r.add("spring.datasource.username", postgres::getUsername);
//    r.add("spring.datasource.password", postgres::getPassword);
//
//    r.add("spring.rabbitmq.host", rabbit::getHost);
//    r.add("spring.rabbitmq.port", () -> rabbit.getAmqpPort());
//
//    if (pricingServer == null) {
//      pricingServer = new MockWebServer();
//      pricingServer.start();
//    }
//    r.add("app.pricing.base-url", () -> pricingServer.url("/").toString());
//    r.add("app.outbox.poll-ms", () -> "200");
//  }
//
//  @AfterAll
//  static void shutdown() throws Exception {
//    if (pricingServer != null) pricingServer.shutdown();
//  }
//
//  @Autowired RabbitTemplate rabbitTemplate;
//
//  @Test
//  void commandGoesToDlqAfterRetries() {
//    pricingServer.enqueue(new MockResponse().setResponseCode(500));
//
//    String cmd = "{\"customerId\":\"cust-1\",\"currency\":\"EUR\",\"items\":[{\"sku\":\"SKU-1\",\"quantity\":1}]}";
//
//    rabbitTemplate.convertAndSend("app.exchange", "order.create", cmd);
//
//    Awaitility.await()
//        .atMost(Duration.ofSeconds(20))
//        .pollInterval(Duration.ofMillis(250))
//        .until(() -> rabbitTemplate.receive("order.command.dlq") != null);
//  }
}
