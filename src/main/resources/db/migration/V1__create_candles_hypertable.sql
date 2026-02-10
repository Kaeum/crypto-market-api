CREATE EXTENSION IF NOT EXISTS timescaledb;

CREATE TABLE candles (
    exchange       VARCHAR(20)    NOT NULL,
    base_currency  VARCHAR(10)    NOT NULL,
    quote_currency VARCHAR(10)    NOT NULL,
    interval       VARCHAR(5)     NOT NULL,
    open_time      TIMESTAMPTZ    NOT NULL,
    open_price     NUMERIC(24,8)  NOT NULL,
    high_price     NUMERIC(24,8)  NOT NULL,
    low_price      NUMERIC(24,8)  NOT NULL,
    close_price    NUMERIC(24,8)  NOT NULL,
    volume         NUMERIC(24,8)  NOT NULL,
    PRIMARY KEY (exchange, base_currency, quote_currency, interval, open_time)
);

SELECT create_hypertable('candles', 'open_time');

CREATE INDEX idx_candles_pair_interval ON candles (base_currency, quote_currency, interval, open_time DESC);
