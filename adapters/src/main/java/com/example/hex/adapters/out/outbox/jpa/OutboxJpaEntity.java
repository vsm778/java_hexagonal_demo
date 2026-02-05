package com.example.hex.adapters.out.outbox.jpa;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox")
public class OutboxJpaEntity {
  @Id
  public UUID id;

  @Column(name="aggregate_type", nullable=false)
  public String aggregateType;

  @Column(name="aggregate_id", nullable=false)
  public UUID aggregateId;

  @Column(name="event_type", nullable=false)
  public String eventType;

  @Column(columnDefinition = "jsonb", nullable=false)
  public String payload;

  @Column(name="created_at", nullable=false)
  public Instant createdAt;

  @Column(name="published_at")
  public Instant publishedAt;

  @Column(name="publish_attempts", nullable=false)
  public int publishAttempts;

  @Column(name="last_error")
  public String lastError;
}
