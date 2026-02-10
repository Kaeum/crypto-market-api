package com.cryptomarket.domain.market;

import java.math.BigDecimal;
import java.time.Instant;

public record Ticker(
        Exchange exchange,
        MarketPair pair,
        BigDecimal price,
        BigDecimal volume24h,
        BigDecimal high24h,
        BigDecimal low24h,
        BigDecimal changePercent24h,
        Instant timestamp
) {
}
