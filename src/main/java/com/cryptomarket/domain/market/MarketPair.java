package com.cryptomarket.domain.market;

public record MarketPair(String base, String quote) {

    public MarketPair {
        base = base.toUpperCase();
        quote = quote.toUpperCase();
    }

    public String symbol() {
        return base + "-" + quote;
    }

    public static MarketPair of(String base, String quote) {
        return new MarketPair(base, quote);
    }

    public static MarketPair fromSymbol(String symbol) {
        String[] parts = symbol.split("-");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid symbol format: " + symbol + " (expected BASE-QUOTE)");
        }
        return new MarketPair(parts[0], parts[1]);
    }

    @Override
    public String toString() {
        return symbol();
    }
}
