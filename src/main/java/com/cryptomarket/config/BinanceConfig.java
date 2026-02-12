package com.cryptomarket.config;

import com.cryptomarket.exchange.binance.*;
import com.cryptomarket.exchange.common.ExchangeCircuitBreaker;
import tools.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class BinanceConfig {

    @Bean
    public BinanceSymbolMapper binanceSymbolMapper() {
        return new BinanceSymbolMapper();
    }

    @Bean
    public BinanceNormalizer binanceNormalizer(BinanceSymbolMapper symbolMapper) {
        return new BinanceNormalizer(symbolMapper);
    }

    @Bean
    public BinanceRestClient binanceRestClient(RestClient.Builder restClientBuilder,
                                                ObjectMapper objectMapper,
                                                BinanceSymbolMapper symbolMapper) {
        return new BinanceRestClient(restClientBuilder, objectMapper, symbolMapper);
    }

    @Bean
    public BinanceWebSocketHandler binanceWebSocketHandler(BinanceNormalizer normalizer,
                                                            ObjectMapper objectMapper,
                                                            BinanceSymbolMapper symbolMapper) {
        return new BinanceWebSocketHandler(normalizer, objectMapper, symbolMapper);
    }

    @Bean
    public BinanceConnector binanceConnector(BinanceRestClient restClient,
                                              BinanceWebSocketHandler webSocketHandler,
                                              BinanceNormalizer normalizer,
                                              BinanceSymbolMapper symbolMapper,
                                              ExchangeCircuitBreaker circuitBreaker) {
        return new BinanceConnector(restClient, webSocketHandler, normalizer, symbolMapper, circuitBreaker);
    }
}
