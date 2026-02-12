package com.cryptomarket.exchange.binance;

import com.cryptomarket.domain.market.CandleInterval;
import com.cryptomarket.domain.market.MarketPair;
import com.cryptomarket.exchange.binance.dto.BinanceCandleResponse;
import com.cryptomarket.exchange.binance.dto.BinanceTickerResponse;
import com.cryptomarket.exchange.binance.dto.BinanceTradeResponse;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

public class BinanceRestClient {

    private static final Logger log = LoggerFactory.getLogger(BinanceRestClient.class);
    private static final String BASE_URL = "https://api.binance.com";

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final BinanceSymbolMapper symbolMapper;

    public BinanceRestClient(RestClient.Builder restClientBuilder, ObjectMapper objectMapper,
                              BinanceSymbolMapper symbolMapper) {
        this.restClient = restClientBuilder.baseUrl(BASE_URL).build();
        this.objectMapper = objectMapper;
        this.symbolMapper = symbolMapper;
    }

    public BinanceRestClient(String baseUrl, RestClient.Builder restClientBuilder,
                              ObjectMapper objectMapper, BinanceSymbolMapper symbolMapper) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
        this.objectMapper = objectMapper;
        this.symbolMapper = symbolMapper;
    }

    public BinanceTickerResponse getTicker24h(MarketPair pair) {
        String symbol = symbolMapper.toExchangeSymbol(pair);
        return restClient.get()
                .uri("/api/v3/ticker/24hr?symbol={symbol}", symbol)
                .retrieve()
                .body(BinanceTickerResponse.class);
    }

    public List<BinanceCandleResponse> getKlines(MarketPair pair, CandleInterval interval, int limit) {
        String symbol = symbolMapper.toExchangeSymbol(pair);
        String binanceInterval = toBinanceInterval(interval);

        String json = restClient.get()
                .uri("/api/v3/klines?symbol={symbol}&interval={interval}&limit={limit}",
                        symbol, binanceInterval, limit)
                .retrieve()
                .body(String.class);

        return parseKlinesResponse(json);
    }

    public List<BinanceTradeResponse> getRecentTrades(MarketPair pair, int limit) {
        String symbol = symbolMapper.toExchangeSymbol(pair);
        return List.of(restClient.get()
                .uri("/api/v3/trades?symbol={symbol}&limit={limit}", symbol, limit)
                .retrieve()
                .body(BinanceTradeResponse[].class));
    }

    private List<BinanceCandleResponse> parseKlinesResponse(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            List<BinanceCandleResponse> candles = new ArrayList<>();
            for (JsonNode kline : root) {
                candles.add(new BinanceCandleResponse(
                        kline.get(0).asLong(),
                        kline.get(1).asText(),
                        kline.get(2).asText(),
                        kline.get(3).asText(),
                        kline.get(4).asText(),
                        kline.get(5).asText()
                ));
            }
            return candles;
        } catch (JacksonException e) {
            throw new RuntimeException("Failed to parse Binance klines response", e);
        }
    }

    private String toBinanceInterval(CandleInterval interval) {
        return switch (interval) {
            case M1 -> "1m";
            case M5 -> "5m";
            case H1 -> "1h";
            case D1 -> "1d";
        };
    }
}
