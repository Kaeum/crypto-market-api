package com.cryptomarket.exchange;

import com.cryptomarket.domain.market.Ticker;
import com.cryptomarket.domain.market.Trade;

public interface MarketDataCallback {

    default void onTicker(Ticker ticker) {}

    default void onTrade(Trade trade) {}

    default void onError(Exception e) {}
}
