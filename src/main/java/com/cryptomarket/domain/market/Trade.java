package com.cryptomarket.domain.market;

import java.math.BigDecimal;
import java.time.Instant;

public record Trade(
        Exchange exchange,
        MarketPair pair,
        String tradeId,
        BigDecimal price,
        BigDecimal quantity,
        boolean buyerMaker,
        Instant timestamp
) {
}
