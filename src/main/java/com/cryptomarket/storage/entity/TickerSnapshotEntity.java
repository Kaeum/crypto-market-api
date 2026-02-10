package com.cryptomarket.storage.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "ticker_snapshots")
public class TickerSnapshotEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exchange", nullable = false, length = 20)
    private String exchange;

    @Column(name = "base_currency", nullable = false, length = 10)
    private String baseCurrency;

    @Column(name = "quote_currency", nullable = false, length = 10)
    private String quoteCurrency;

    @Column(name = "price", nullable = false, precision = 24, scale = 8)
    private BigDecimal price;

    @Column(name = "volume_24h", precision = 24, scale = 8)
    private BigDecimal volume24h;

    @Column(name = "high_24h", precision = 24, scale = 8)
    private BigDecimal high24h;

    @Column(name = "low_24h", precision = 24, scale = 8)
    private BigDecimal low24h;

    @Column(name = "change_percent_24h", precision = 10, scale = 4)
    private BigDecimal changePercent24h;

    @Column(name = "captured_at", nullable = false)
    private Instant capturedAt;

    protected TickerSnapshotEntity() {
    }

    public TickerSnapshotEntity(String exchange, String baseCurrency, String quoteCurrency,
                                 BigDecimal price, BigDecimal volume24h,
                                 BigDecimal high24h, BigDecimal low24h,
                                 BigDecimal changePercent24h, Instant capturedAt) {
        this.exchange = exchange;
        this.baseCurrency = baseCurrency;
        this.quoteCurrency = quoteCurrency;
        this.price = price;
        this.volume24h = volume24h;
        this.high24h = high24h;
        this.low24h = low24h;
        this.changePercent24h = changePercent24h;
        this.capturedAt = capturedAt;
    }

    public Long getId() { return id; }
    public String getExchange() { return exchange; }
    public String getBaseCurrency() { return baseCurrency; }
    public String getQuoteCurrency() { return quoteCurrency; }
    public BigDecimal getPrice() { return price; }
    public BigDecimal getVolume24h() { return volume24h; }
    public BigDecimal getHigh24h() { return high24h; }
    public BigDecimal getLow24h() { return low24h; }
    public BigDecimal getChangePercent24h() { return changePercent24h; }
    public Instant getCapturedAt() { return capturedAt; }
}
