package com.example.hex.bootstrap;

import com.example.hex.adapters.in.rabbit.OrderCommandListener;
import com.example.hex.adapters.out.http.PricingApi;
import com.example.hex.adapters.out.http.PricingHttpClient;
import com.example.hex.adapters.out.outbox.OutboxOrderEventPublisher;
import com.example.hex.adapters.out.outbox.OutboxPublisherJob;
import com.example.hex.adapters.out.outbox.OutboxRepository;
import com.example.hex.adapters.out.persistence.OrderSpringDataRepository;
import com.example.hex.adapters.out.persistence.PostgresOrderRepositoryAdapter;
import com.example.hex.application.port.in.CreateOrderUseCase;
import com.example.hex.application.port.out.OrderEventPublisherPort;
import com.example.hex.application.port.out.OrderRepositoryPort;
import com.example.hex.application.port.out.PricingPort;
import com.example.hex.application.service.CreateOrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
//import org.springframework.amqp.rabbit.retry.RetryInterceptorBuilder;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.amqp.support.converter.SimpleMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestClient;
//import org.springframework.web.service.invoker.HttpServiceProxyFactory;
//import org.springframework.web.service.invoker.RestClientAdapter;

import java.time.Clock;

@Configuration
@EnableScheduling
public class WiringConfig {

  // ----- Core/application beans -----

  @Bean
  public Clock clock() {
    return Clock.systemUTC();
  }

  @Bean
  public CreateOrderUseCase createOrderUseCase(PricingPort pricingPort,
                                              OrderRepositoryPort repo,
                                              OrderEventPublisherPort publisher,
                                              Clock clock) {
    var core = new CreateOrderService(pricingPort, repo, publisher, clock);
    return new TransactionalCreateOrderUseCase(core);
  }

  // ----- Outbound adapters -----

  @Bean
  public OrderRepositoryPort orderRepositoryPort(OrderSpringDataRepository repo) {
    return new PostgresOrderRepositoryAdapter(repo);
  }

  @Bean
  public PricingPort pricingPort(PricingApi api) {
    return new PricingHttpClient(api);
  }

  @Bean
  public PricingApi pricingApi(@Value("${app.pricing.base-url}") String baseUrl) {
    RestClient restClient = RestClient.builder()
        .baseUrl(baseUrl)
        .build();

//    HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
//        .build();

    return null;//factory.createClient(PricingApi.class);
  }

  @Bean
  public OrderEventPublisherPort orderEventPublisherPort(OutboxRepository repo, ObjectMapper om, Clock clock) {
    return new OutboxOrderEventPublisher(repo, om, clock);
  }

  @Bean
  public OutboxPublisherJob outboxPublisherJob(OutboxRepository repo,
                                              RabbitTemplate rabbitTemplate,
                                              Clock clock,
                                              @Value("${app.rabbit.exchange}") String exchange) {
    return new OutboxPublisherJob(repo, rabbitTemplate, clock, exchange);
  }

  // ----- Inbound adapters -----

  @Bean
  public OrderCommandListener orderCommandListener(CreateOrderUseCase useCase, ObjectMapper om) {
    return new OrderCommandListener(useCase, om);
  }

  // ----- RabbitMQ infra -----

  @Bean
  public MessageConverter messageConverter() {
    // We intentionally use SimpleMessageConverter so String payloads stay String.
    // Commands and events in this demo are JSON strings; adapters parse them explicitly.
    return new SimpleMessageConverter();
  }

  @Bean
  public RabbitTemplate rabbitTemplate(ConnectionFactory cf, MessageConverter mc) {
    RabbitTemplate tpl = new RabbitTemplate(cf);
    tpl.setMessageConverter(mc);
    return tpl;
  }

  @Bean
  public DirectExchange appExchange(@Value("${app.rabbit.exchange}") String exchange) {
    return new DirectExchange(exchange, true, false);
  }

  @Bean
  public Queue commandQueue(@Value("${app.rabbit.command-queue}") String q) {
    return QueueBuilder.durable(q).build();
  }

  @Bean
  public Queue orderCreatedQueue(@Value("${app.rabbit.order-created-queue}") String q) {
    return QueueBuilder.durable(q).build();
  }

  @Bean
  public Binding bindCommandQueue(DirectExchange ex,
                                 Queue commandQueue,
                                 @Value("${app.rabbit.command-routing-key}") String rk) {
    return BindingBuilder.bind(commandQueue).to(ex).with(rk);
  }

  @Bean
  public Binding bindOrderCreatedQueue(DirectExchange ex,
                                      Queue orderCreatedQueue,
                                      @Value("${app.rabbit.order-created-routing-key}") String rk) {
    return BindingBuilder.bind(orderCreatedQueue).to(ex).with(rk);
  }

  // ----- DLQ / Retry policy for inbound listener -----

  @Bean
  public DirectExchange dlqExchange() {
    return new DirectExchange("app.dlq.exchange", true, false);
  }

  @Bean
  public Queue commandDlqQueue() {
    return QueueBuilder.durable("order.command.dlq").build();
  }

  @Bean
  public Binding bindCommandDlq(DirectExchange dlqExchange, Queue commandDlqQueue) {
    return BindingBuilder.bind(commandDlqQueue).to(dlqExchange).with("order.create.dlq");
  }

  @Bean
  public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
      ConnectionFactory cf,
      MessageConverter mc,
      RabbitTemplate rabbitTemplate
  ) {
    var factory = new SimpleRabbitListenerContainerFactory();
    factory.setConnectionFactory(cf);
    factory.setMessageConverter(mc);

    // absolutely no infinite requeue loops
    factory.setDefaultRequeueRejected(false);

    var recoverer = new RepublishMessageRecoverer(rabbitTemplate, "app.dlq.exchange", "order.create.dlq");

//    var interceptor = RetryInterceptorBuilder.stateless()
//        .maxAttempts(3)
//        .backOffOptions(500, 2.0, 5000)
//        .recoverer(recoverer)
//        .build();
//
//    factory.setAdviceChain(interceptor);
    return factory;
  }
}
