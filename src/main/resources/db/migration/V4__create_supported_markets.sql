CREATE TABLE supported_markets (
    id              BIGSERIAL    PRIMARY KEY,
    exchange        VARCHAR(20)  NOT NULL,
    base_currency   VARCHAR(10)  NOT NULL,
    quote_currency  VARCHAR(10)  NOT NULL,
    exchange_symbol VARCHAR(30)  NOT NULL,
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    UNIQUE (exchange, base_currency, quote_currency)
);
