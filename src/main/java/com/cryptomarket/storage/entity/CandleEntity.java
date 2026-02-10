package com.cryptomarket.storage.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "candles")
@IdClass(CandleId.class)
public class CandleEntity {

    @Id
    @Column(name = "exchange", nullable = false, length = 20)
    private String exchange;

    @Id
    @Column(name = "base_currency", nullable = false, length = 10)
    private String baseCurrency;

    @Id
    @Column(name = "quote_currency", nullable = false, length = 10)
    private String quoteCurrency;

    @Id
    @Column(name = "interval", nullable = false, length = 5)
    private String interval;

    @Id
    @Column(name = "open_time", nullable = false)
    private Instant openTime;

    @Column(name = "open_price", nullable = false, precision = 24, scale = 8)
    private BigDecimal open;

    @Column(name = "high_price", nullable = false, precision = 24, scale = 8)
    private BigDecimal high;

    @Column(name = "low_price", nullable = false, precision = 24, scale = 8)
    private BigDecimal low;

    @Column(name = "close_price", nullable = false, precision = 24, scale = 8)
    private BigDecimal close;

    @Column(name = "volume", nullable = false, precision = 24, scale = 8)
    private BigDecimal volume;

    protected CandleEntity() {
    }

    public CandleEntity(String exchange, String baseCurrency, String quoteCurrency,
                         String interval, Instant openTime,
                         BigDecimal open, BigDecimal high, BigDecimal low,
                         BigDecimal close, BigDecimal volume) {
        this.exchange = exchange;
        this.baseCurrency = baseCurrency;
        this.quoteCurrency = quoteCurrency;
        this.interval = interval;
        this.openTime = openTime;
        this.open = open;
        this.high = high;
        this.low = low;
        this.close = close;
        this.volume = volume;
    }

    public String getExchange() { return exchange; }
    public String getBaseCurrency() { return baseCurrency; }
    public String getQuoteCurrency() { return quoteCurrency; }
    public String getInterval() { return interval; }
    public Instant getOpenTime() { return openTime; }
    public BigDecimal getOpen() { return open; }
    public BigDecimal getHigh() { return high; }
    public BigDecimal getLow() { return low; }
    public BigDecimal getClose() { return close; }
    public BigDecimal getVolume() { return volume; }
}
