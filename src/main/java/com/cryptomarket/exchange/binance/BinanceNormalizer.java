package com.cryptomarket.exchange.binance;

import com.cryptomarket.domain.market.*;
import com.cryptomarket.exchange.binance.dto.*;

import java.math.BigDecimal;
import java.time.Instant;

public class BinanceNormalizer {

    private final BinanceSymbolMapper symbolMapper;

    public BinanceNormalizer(BinanceSymbolMapper symbolMapper) {
        this.symbolMapper = symbolMapper;
    }

    public Ticker normalizeTicker(BinanceTickerResponse response) {
        MarketPair pair = symbolMapper.fromExchangeSymbol(response.symbol());
        return new Ticker(
                Exchange.BINANCE,
                pair,
                new BigDecimal(response.lastPrice()),
                new BigDecimal(response.volume()),
                new BigDecimal(response.highPrice()),
                new BigDecimal(response.lowPrice()),
                new BigDecimal(response.priceChangePercent()),
                Instant.now()
        );
    }

    public Ticker normalizeWsTicker(BinanceWsTickerMessage msg) {
        MarketPair pair = symbolMapper.fromExchangeSymbol(msg.symbol());
        return new Ticker(
                Exchange.BINANCE,
                pair,
                new BigDecimal(msg.lastPrice()),
                new BigDecimal(msg.volume()),
                new BigDecimal(msg.highPrice()),
                new BigDecimal(msg.lowPrice()),
                new BigDecimal(msg.priceChangePercent()),
                Instant.ofEpochMilli(msg.eventTime())
        );
    }

    public Candle normalizeCandle(String symbol, CandleInterval interval, BinanceCandleResponse response) {
        MarketPair pair = symbolMapper.fromExchangeSymbol(symbol);
        return new Candle(
                Exchange.BINANCE,
                pair,
                interval,
                Instant.ofEpochMilli(response.openTime()),
                new BigDecimal(response.open()),
                new BigDecimal(response.high()),
                new BigDecimal(response.low()),
                new BigDecimal(response.close()),
                new BigDecimal(response.volume())
        );
    }

    public Trade normalizeTrade(String symbol, BinanceTradeResponse response) {
        MarketPair pair = symbolMapper.fromExchangeSymbol(symbol);
        return new Trade(
                Exchange.BINANCE,
                pair,
                String.valueOf(response.id()),
                new BigDecimal(response.price()),
                new BigDecimal(response.qty()),
                response.isBuyerMaker(),
                Instant.ofEpochMilli(response.time())
        );
    }

    public Trade normalizeWsTrade(BinanceWsTradeMessage msg) {
        MarketPair pair = symbolMapper.fromExchangeSymbol(msg.symbol());
        return new Trade(
                Exchange.BINANCE,
                pair,
                String.valueOf(msg.tradeId()),
                new BigDecimal(msg.price()),
                new BigDecimal(msg.quantity()),
                msg.buyerMaker(),
                Instant.ofEpochMilli(msg.tradeTime())
        );
    }
}
