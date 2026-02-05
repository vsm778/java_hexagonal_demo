package com.example.hex.adapters.out.outbox;

import com.example.hex.adapters.out.outbox.jpa.OutboxJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface OutboxRepository extends JpaRepository<OutboxJpaEntity, UUID> {

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select o from OutboxJpaEntity o where o.publishedAt is null order by o.createdAt asc")
  List<OutboxJpaEntity> findUnpublishedForUpdate(Pageable pageable);

  @Modifying
  @Query("update OutboxJpaEntity o set o.publishedAt = :ts where o.id = :id and o.publishedAt is null")
  int markPublished(@Param("id") UUID id, @Param("ts") Instant ts);
}
