package com.cryptomarket.exchange.binance;

import com.cryptomarket.domain.market.MarketPair;
import com.cryptomarket.domain.market.Ticker;
import com.cryptomarket.domain.market.Trade;
import com.cryptomarket.exchange.MarketDataCallback;
import com.cryptomarket.exchange.binance.dto.BinanceWsTickerMessage;
import com.cryptomarket.exchange.binance.dto.BinanceWsTradeMessage;
import com.cryptomarket.exchange.common.WebSocketConnectionManager;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.WebSocket;
import java.util.List;
import java.util.concurrent.CompletionStage;
import java.util.stream.Collectors;

public class BinanceWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(BinanceWebSocketHandler.class);
    private static final String WS_BASE_URL = "wss://stream.binance.com:9443/ws/";

    private final BinanceNormalizer normalizer;
    private final ObjectMapper objectMapper;
    private final BinanceSymbolMapper symbolMapper;

    private WebSocketConnectionManager tickerConnection;
    private WebSocketConnectionManager tradeConnection;

    public BinanceWebSocketHandler(BinanceNormalizer normalizer, ObjectMapper objectMapper,
                                    BinanceSymbolMapper symbolMapper) {
        this.normalizer = normalizer;
        this.objectMapper = objectMapper;
        this.symbolMapper = symbolMapper;
    }

    public void subscribeToTickers(List<MarketPair> pairs, MarketDataCallback callback) {
        String streams = pairs.stream()
                .map(p -> symbolMapper.toExchangeSymbol(p).toLowerCase() + "@ticker")
                .collect(Collectors.joining("/"));

        URI uri = URI.create(WS_BASE_URL + streams);
        tickerConnection = new WebSocketConnectionManager(
                "binance-ticker",
                uri,
                new TickerListener(callback)
        );
        tickerConnection.connect();
    }

    public void subscribeToTrades(List<MarketPair> pairs, MarketDataCallback callback) {
        String streams = pairs.stream()
                .map(p -> symbolMapper.toExchangeSymbol(p).toLowerCase() + "@trade")
                .collect(Collectors.joining("/"));

        URI uri = URI.create(WS_BASE_URL + streams);
        tradeConnection = new WebSocketConnectionManager(
                "binance-trade",
                uri,
                new TradeListener(callback)
        );
        tradeConnection.connect();
    }

    public void disconnect() {
        if (tickerConnection != null) tickerConnection.disconnect();
        if (tradeConnection != null) tradeConnection.disconnect();
    }

    public boolean isConnected() {
        return (tickerConnection != null && tickerConnection.isConnected())
                || (tradeConnection != null && tradeConnection.isConnected());
    }

    private class TickerListener implements WebSocket.Listener {
        private final MarketDataCallback callback;
        private final StringBuilder buffer = new StringBuilder();

        TickerListener(MarketDataCallback callback) {
            this.callback = callback;
        }

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            buffer.append(data);
            if (last) {
                processTickerMessage(buffer.toString());
                buffer.setLength(0);
            }
            webSocket.request(1);
            return null;
        }

        @Override
        public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
            log.info("Binance ticker WebSocket closed: {} {}", statusCode, reason);
            if (tickerConnection != null) tickerConnection.scheduleReconnect();
            return null;
        }

        @Override
        public void onError(WebSocket webSocket, Throwable error) {
            log.error("Binance ticker WebSocket error", error);
            callback.onError(error instanceof Exception e ? e : new RuntimeException(error));
            if (tickerConnection != null) tickerConnection.scheduleReconnect();
        }

        private void processTickerMessage(String json) {
            try {
                BinanceWsTickerMessage msg = objectMapper.readValue(json, BinanceWsTickerMessage.class);
                if ("24hrTicker".equals(msg.eventType())) {
                    Ticker ticker = normalizer.normalizeWsTicker(msg);
                    callback.onTicker(ticker);
                }
            } catch (Exception e) {
                log.warn("Failed to parse Binance ticker message: {}", e.getMessage());
            }
        }
    }

    private class TradeListener implements WebSocket.Listener {
        private final MarketDataCallback callback;
        private final StringBuilder buffer = new StringBuilder();

        TradeListener(MarketDataCallback callback) {
            this.callback = callback;
        }

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            buffer.append(data);
            if (last) {
                processTradeMessage(buffer.toString());
                buffer.setLength(0);
            }
            webSocket.request(1);
            return null;
        }

        @Override
        public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
            log.info("Binance trade WebSocket closed: {} {}", statusCode, reason);
            if (tradeConnection != null) tradeConnection.scheduleReconnect();
            return null;
        }

        @Override
        public void onError(WebSocket webSocket, Throwable error) {
            log.error("Binance trade WebSocket error", error);
            callback.onError(error instanceof Exception e ? e : new RuntimeException(error));
            if (tradeConnection != null) tradeConnection.scheduleReconnect();
        }

        private void processTradeMessage(String json) {
            try {
                BinanceWsTradeMessage msg = objectMapper.readValue(json, BinanceWsTradeMessage.class);
                if ("trade".equals(msg.eventType())) {
                    Trade trade = normalizer.normalizeWsTrade(msg);
                    callback.onTrade(trade);
                }
            } catch (Exception e) {
                log.warn("Failed to parse Binance trade message: {}", e.getMessage());
            }
        }
    }
}
