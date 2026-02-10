package com.cryptomarket.storage.repository;

import com.cryptomarket.storage.entity.SupportedMarketEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SupportedMarketRepository extends JpaRepository<SupportedMarketEntity, Long> {

    List<SupportedMarketEntity> findByActiveTrue();

    List<SupportedMarketEntity> findByExchangeAndActiveTrue(String exchange);
}
