package com.cryptomarket.domain.apikey;

import java.time.Instant;

public record ApiKey(
        String keyId,
        String secretHash,
        RatePlan plan,
        boolean enabled,
        Instant createdAt
) {
}
