package com.cryptomarket.exchange.binance.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BinanceWsTradeMessage(
        @JsonProperty("e") String eventType,
        @JsonProperty("s") String symbol,
        @JsonProperty("t") long tradeId,
        @JsonProperty("p") String price,
        @JsonProperty("q") String quantity,
        @JsonProperty("m") boolean buyerMaker,
        @JsonProperty("T") long tradeTime
) {
}
