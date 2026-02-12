package com.cryptomarket.exchange.binance.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BinanceTradeResponse(
        @JsonProperty("id") long id,
        @JsonProperty("price") String price,
        @JsonProperty("qty") String qty,
        @JsonProperty("time") long time,
        @JsonProperty("isBuyerMaker") boolean isBuyerMaker
) {
}
