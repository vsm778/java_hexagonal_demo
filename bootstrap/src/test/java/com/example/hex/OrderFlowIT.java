package com.example.hex;

//import okhttp3.mockwebserver.MockResponse;
//import okhttp3.mockwebserver.MockWebServer;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderFlowIT {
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
//
//    // speed up outbox polling for tests
//    r.add("app.outbox.poll-ms", () -> "200");
//  }
//
//  @AfterAll
//  static void shutdown() throws Exception {
//    if (pricingServer != null) pricingServer.shutdown();
//  }
//
//  @Autowired TestRestTemplate rest;
//  @Autowired RabbitTemplate rabbitTemplate;
//
//  @Test
//  void createOrder_persistsAndPublishesEvent() {
//    pricingServer.enqueue(new MockResponse()
//        .setResponseCode(200)
//        .addHeader("Content-Type", "application/json")
//        .setBody("{\"total\":\"12.34\",\"currency\":\"EUR\"}"));
//
//    String req = "{\"customerId\":\"cust-1\",\"currency\":\"EUR\",\"items\":[{\"sku\":\"SKU-1\",\"quantity\":2}]}";
//
//    ResponseEntity<String> resp = rest.postForEntity("/orders",
//        new HttpEntity<>(req, jsonHeaders()), String.class);
//
//    Assertions.assertEquals(200, resp.getStatusCode().value());
//
//    Awaitility.await()
//        .atMost(Duration.ofSeconds(15))
//        .pollInterval(Duration.ofMillis(250))
//        .until(() -> rabbitTemplate.receive("order.created.q") != null);
//  }
//
//  private HttpHeaders jsonHeaders() {
//    HttpHeaders h = new HttpHeaders();
//    h.setContentType(MediaType.APPLICATION_JSON);
//    return h;
//  }
}
