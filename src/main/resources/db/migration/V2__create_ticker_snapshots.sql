CREATE TABLE ticker_snapshots (
    id                 BIGSERIAL      PRIMARY KEY,
    exchange           VARCHAR(20)    NOT NULL,
    base_currency      VARCHAR(10)    NOT NULL,
    quote_currency     VARCHAR(10)    NOT NULL,
    price              NUMERIC(24,8)  NOT NULL,
    volume_24h         NUMERIC(24,8),
    high_24h           NUMERIC(24,8),
    low_24h            NUMERIC(24,8),
    change_percent_24h NUMERIC(10,4),
    captured_at        TIMESTAMPTZ    NOT NULL
);

CREATE INDEX idx_ticker_snapshots_pair ON ticker_snapshots (base_currency, quote_currency, captured_at DESC);
CREATE INDEX idx_ticker_snapshots_exchange ON ticker_snapshots (exchange, base_currency, quote_currency, captured_at DESC);
