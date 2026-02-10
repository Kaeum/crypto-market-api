package com.cryptomarket.storage.repository;

import com.cryptomarket.storage.entity.CandleEntity;
import com.cryptomarket.storage.entity.CandleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;

public interface CandleRepository extends JpaRepository<CandleEntity, CandleId> {

    @Query("""
            SELECT c FROM CandleEntity c
            WHERE c.baseCurrency = :base AND c.quoteCurrency = :quote
            AND c.interval = :interval AND c.openTime >= :from AND c.openTime < :to
            ORDER BY c.openTime ASC
            """)
    List<CandleEntity> findByPairAndInterval(String base, String quote,
                                              String interval, Instant from, Instant to);

    @Query("""
            SELECT c FROM CandleEntity c
            WHERE c.exchange = :exchange AND c.baseCurrency = :base AND c.quoteCurrency = :quote
            AND c.interval = :interval AND c.openTime >= :from AND c.openTime < :to
            ORDER BY c.openTime ASC
            """)
    List<CandleEntity> findByExchangeAndPairAndInterval(String exchange, String base, String quote,
                                                         String interval, Instant from, Instant to);
}
