package com.cryptomarket.exchange.common;

import com.cryptomarket.domain.market.MarketPair;

public interface SymbolMapper {

    String toExchangeSymbol(MarketPair pair);

    MarketPair fromExchangeSymbol(String exchangeSymbol);
}
