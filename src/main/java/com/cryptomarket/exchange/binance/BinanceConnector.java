package com.cryptomarket.exchange.binance;

import com.cryptomarket.domain.market.*;
import com.cryptomarket.exchange.ExchangeConnector;
import com.cryptomarket.exchange.MarketDataCallback;
import com.cryptomarket.exchange.common.ExchangeCircuitBreaker;

import java.util.List;

public class BinanceConnector implements ExchangeConnector {

    private final BinanceRestClient restClient;
    private final BinanceWebSocketHandler webSocketHandler;
    private final BinanceNormalizer normalizer;
    private final BinanceSymbolMapper symbolMapper;
    private final ExchangeCircuitBreaker circuitBreaker;

    public BinanceConnector(BinanceRestClient restClient,
                             BinanceWebSocketHandler webSocketHandler,
                             BinanceNormalizer normalizer,
                             BinanceSymbolMapper symbolMapper,
                             ExchangeCircuitBreaker circuitBreaker) {
        this.restClient = restClient;
        this.webSocketHandler = webSocketHandler;
        this.normalizer = normalizer;
        this.symbolMapper = symbolMapper;
        this.circuitBreaker = circuitBreaker;
    }

    @Override
    public Exchange exchange() {
        return Exchange.BINANCE;
    }

    @Override
    public Ticker getTicker(MarketPair pair) {
        return circuitBreaker.execute(Exchange.BINANCE,
                () -> normalizer.normalizeTicker(restClient.getTicker24h(pair)));
    }

    @Override
    public List<Candle> getCandles(MarketPair pair, CandleInterval interval, int limit) {
        return circuitBreaker.execute(Exchange.BINANCE, () -> {
            String symbol = symbolMapper.toExchangeSymbol(pair);
            return restClient.getKlines(pair, interval, limit).stream()
                    .map(raw -> normalizer.normalizeCandle(symbol, interval, raw))
                    .toList();
        });
    }

    @Override
    public List<Trade> getRecentTrades(MarketPair pair, int limit) {
        return circuitBreaker.execute(Exchange.BINANCE, () -> {
            String symbol = symbolMapper.toExchangeSymbol(pair);
            return restClient.getRecentTrades(pair, limit).stream()
                    .map(raw -> normalizer.normalizeTrade(symbol, raw))
                    .toList();
        });
    }

    @Override
    public void subscribeToTicker(List<MarketPair> pairs, MarketDataCallback callback) {
        webSocketHandler.subscribeToTickers(pairs, callback);
    }

    @Override
    public void subscribeToTrades(List<MarketPair> pairs, MarketDataCallback callback) {
        webSocketHandler.subscribeToTrades(pairs, callback);
    }

    @Override
    public void disconnect() {
        webSocketHandler.disconnect();
    }

    @Override
    public boolean isConnected() {
        return webSocketHandler.isConnected();
    }
}
