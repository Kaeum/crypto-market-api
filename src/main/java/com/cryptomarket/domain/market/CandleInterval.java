package com.cryptomarket.domain.market;

public enum CandleInterval {
    M1("1m"),
    M5("5m"),
    H1("1h"),
    D1("1d");

    private final String label;

    CandleInterval(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static CandleInterval fromLabel(String label) {
        for (CandleInterval interval : values()) {
            if (interval.label.equals(label)) {
                return interval;
            }
        }
        throw new IllegalArgumentException("Unknown interval: " + label);
    }
}
