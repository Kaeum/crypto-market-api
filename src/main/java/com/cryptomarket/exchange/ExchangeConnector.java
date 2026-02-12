package com.cryptomarket.exchange;

import com.cryptomarket.domain.market.*;

import java.util.List;

public interface ExchangeConnector {

    Exchange exchange();

    Ticker getTicker(MarketPair pair);

    List<Candle> getCandles(MarketPair pair, CandleInterval interval, int limit);

    List<Trade> getRecentTrades(MarketPair pair, int limit);

    void subscribeToTicker(List<MarketPair> pairs, MarketDataCallback callback);

    void subscribeToTrades(List<MarketPair> pairs, MarketDataCallback callback);

    void disconnect();

    boolean isConnected();
}
