package com.example.hex.adapters.out.persistence;

import com.example.hex.adapters.out.persistence.jpa.OrderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderSpringDataRepository extends JpaRepository<OrderJpaEntity, UUID> {}
