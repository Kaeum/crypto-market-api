package com.cryptomarket.exchange.binance.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BinanceWsTickerMessage(
        @JsonProperty("e") String eventType,
        @JsonProperty("s") String symbol,
        @JsonProperty("c") String lastPrice,
        @JsonProperty("v") String volume,
        @JsonProperty("h") String highPrice,
        @JsonProperty("l") String lowPrice,
        @JsonProperty("P") String priceChangePercent,
        @JsonProperty("E") long eventTime
) {
}
