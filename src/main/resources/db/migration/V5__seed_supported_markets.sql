-- Binance
INSERT INTO supported_markets (exchange, base_currency, quote_currency, exchange_symbol) VALUES
('BINANCE', 'BTC', 'USDT', 'BTCUSDT'),
('BINANCE', 'ETH', 'USDT', 'ETHUSDT'),
('BINANCE', 'XRP', 'USDT', 'XRPUSDT'),
('BINANCE', 'SOL', 'USDT', 'SOLUSDT'),
('BINANCE', 'ADA', 'USDT', 'ADAUSDT');

-- Upbit (KRW markets, quote-base format)
INSERT INTO supported_markets (exchange, base_currency, quote_currency, exchange_symbol) VALUES
('UPBIT', 'BTC', 'KRW', 'KRW-BTC'),
('UPBIT', 'ETH', 'KRW', 'KRW-ETH'),
('UPBIT', 'XRP', 'KRW', 'KRW-XRP'),
('UPBIT', 'SOL', 'KRW', 'KRW-SOL'),
('UPBIT', 'ADA', 'KRW', 'KRW-ADA');

-- Bithumb (KRW markets)
INSERT INTO supported_markets (exchange, base_currency, quote_currency, exchange_symbol) VALUES
('BITHUMB', 'BTC', 'KRW', 'BTC_KRW'),
('BITHUMB', 'ETH', 'KRW', 'ETH_KRW'),
('BITHUMB', 'XRP', 'KRW', 'XRP_KRW'),
('BITHUMB', 'SOL', 'KRW', 'SOL_KRW'),
('BITHUMB', 'ADA', 'KRW', 'ADA_KRW');
