package com.cryptomarket.exchange.binance.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BinanceTickerResponse(
        @JsonProperty("symbol") String symbol,
        @JsonProperty("lastPrice") String lastPrice,
        @JsonProperty("volume") String volume,
        @JsonProperty("highPrice") String highPrice,
        @JsonProperty("lowPrice") String lowPrice,
        @JsonProperty("priceChangePercent") String priceChangePercent
) {
}
