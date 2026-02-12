package com.cryptomarket.exchange.binance;

import com.cryptomarket.domain.market.MarketPair;
import com.cryptomarket.exchange.common.SymbolMapper;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class BinanceSymbolMapper implements SymbolMapper {

    // Binance 심볼은 구분자 없이 표시됨 ex) BTCUSDT, ETHUSDT
    // 스플릿 하려면 심볼을 미리 알고 있어야 한다.
    private static final String[] KNOWN_QUOTES = {"USDT", "BUSD", "BTC", "ETH", "BNB", "USDC"};

    private final Map<String, MarketPair> cache = new ConcurrentHashMap<>();

    @Override
    public String toExchangeSymbol(MarketPair pair) {
        return pair.base() + pair.quote();
    }

    @Override
    public MarketPair fromExchangeSymbol(String exchangeSymbol) {
        return cache.computeIfAbsent(exchangeSymbol, this::parseSymbol);
    }

    private MarketPair parseSymbol(String symbol) {
        String upper = symbol.toUpperCase();
        for (String quote : KNOWN_QUOTES) {
            if (upper.endsWith(quote)) {
                String base = upper.substring(0, upper.length() - quote.length());
                if (!base.isEmpty()) {
                    return MarketPair.of(base, quote);
                }
            }
        }
        throw new IllegalArgumentException("Cannot parse Binance symbol: " + symbol);
    }
}
