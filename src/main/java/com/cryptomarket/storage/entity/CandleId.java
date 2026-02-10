package com.cryptomarket.storage.entity;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

public class CandleId implements Serializable {

    private String exchange;
    private String baseCurrency;
    private String quoteCurrency;
    private String interval;
    private Instant openTime;

    public CandleId() {
    }

    public CandleId(String exchange, String baseCurrency, String quoteCurrency,
                     String interval, Instant openTime) {
        this.exchange = exchange;
        this.baseCurrency = baseCurrency;
        this.quoteCurrency = quoteCurrency;
        this.interval = interval;
        this.openTime = openTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CandleId that = (CandleId) o;
        return Objects.equals(exchange, that.exchange)
                && Objects.equals(baseCurrency, that.baseCurrency)
                && Objects.equals(quoteCurrency, that.quoteCurrency)
                && Objects.equals(interval, that.interval)
                && Objects.equals(openTime, that.openTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(exchange, baseCurrency, quoteCurrency, interval, openTime);
    }
}
