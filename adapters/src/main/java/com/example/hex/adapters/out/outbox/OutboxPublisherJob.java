package com.example.hex.adapters.out.outbox;

import com.example.hex.adapters.out.outbox.jpa.OutboxJpaEntity;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

public class OutboxPublisherJob {

  private final OutboxRepository repo;
  private final RabbitTemplate rabbitTemplate;
  private final Clock clock;
  private final String exchange;

  public OutboxPublisherJob(OutboxRepository repo, RabbitTemplate rabbitTemplate, Clock clock, String exchange) {
    this.repo = repo;
    this.rabbitTemplate = rabbitTemplate;
    this.clock = clock;
    this.exchange = exchange;
  }

  @Scheduled(fixedDelayString = "${app.outbox.poll-ms:500}")
  @Transactional
  public void publish() {
    var batch = repo.findUnpublishedForUpdate(PageRequest.of(0, 50));

    for (OutboxJpaEntity e : batch) {
      try {
        // routingKey = eventType (e.g. order.created)
        rabbitTemplate.convertAndSend(exchange, e.eventType, e.payload);
        repo.markPublished(e.id, clock.instant());
      } catch (Exception ex) {
        e.publishAttempts++;
        e.lastError = ex.getClass().getSimpleName() + ": " + ex.getMessage();
      }
    }
  }
}
