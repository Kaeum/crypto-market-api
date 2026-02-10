package com.cryptomarket.storage.repository;

import com.cryptomarket.storage.entity.TickerSnapshotEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TickerSnapshotRepository extends JpaRepository<TickerSnapshotEntity, Long> {
}
