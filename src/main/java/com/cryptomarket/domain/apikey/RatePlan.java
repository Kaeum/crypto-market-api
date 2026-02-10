package com.cryptomarket.domain.apikey;

public enum RatePlan {
    FREE(60),
    BASIC(300),
    PRO(1000);

    private final int requestsPerMinute;

    RatePlan(int requestsPerMinute) {
        this.requestsPerMinute = requestsPerMinute;
    }

    public int requestsPerMinute() {
        return requestsPerMinute;
    }
}
