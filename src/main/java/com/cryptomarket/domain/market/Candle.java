package com.cryptomarket.domain.market;

import java.math.BigDecimal;
import java.time.Instant;

public record Candle(
        Exchange exchange,
        MarketPair pair,
        CandleInterval interval,
        Instant openTime,
        BigDecimal open,
        BigDecimal high,
        BigDecimal low,
        BigDecimal close,
        BigDecimal volume
) {
}
