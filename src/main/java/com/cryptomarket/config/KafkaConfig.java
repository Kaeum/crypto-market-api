package com.cryptomarket.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public static final String TOPIC_TICKER = "market.ticker";
    public static final String TOPIC_TRADE = "market.trade";
    public static final String TOPIC_CANDLE = "market.candle";

    @Bean
    public NewTopic tickerTopic() {
        return TopicBuilder.name(TOPIC_TICKER)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic tradeTopic() {
        return TopicBuilder.name(TOPIC_TRADE)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic candleTopic() {
        return TopicBuilder.name(TOPIC_CANDLE)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
