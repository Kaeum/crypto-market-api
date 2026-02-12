package com.cryptomarket.exchange.binance.dto;

// [openTime, open, high, low, close, volume, closeTime, quoteVolume, trades, takerBuyBase, takerBuyQuote, ignore]
public record BinanceCandleResponse(
        long openTime,
        String open,
        String high,
        String low,
        String close,
        String volume
) {
}
