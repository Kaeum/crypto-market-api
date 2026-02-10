package com.cryptomarket.storage.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "supported_markets")
public class SupportedMarketEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exchange", nullable = false, length = 20)
    private String exchange;

    @Column(name = "base_currency", nullable = false, length = 10)
    private String baseCurrency;

    @Column(name = "quote_currency", nullable = false, length = 10)
    private String quoteCurrency;

    @Column(name = "exchange_symbol", nullable = false, length = 30)
    private String exchangeSymbol;

    @Column(name = "active", nullable = false)
    private boolean active;

    protected SupportedMarketEntity() {
    }

    public SupportedMarketEntity(String exchange, String baseCurrency, String quoteCurrency,
                                  String exchangeSymbol, boolean active) {
        this.exchange = exchange;
        this.baseCurrency = baseCurrency;
        this.quoteCurrency = quoteCurrency;
        this.exchangeSymbol = exchangeSymbol;
        this.active = active;
    }

    public Long getId() { return id; }
    public String getExchange() { return exchange; }
    public String getBaseCurrency() { return baseCurrency; }
    public String getQuoteCurrency() { return quoteCurrency; }
    public String getExchangeSymbol() { return exchangeSymbol; }
    public boolean isActive() { return active; }
}
