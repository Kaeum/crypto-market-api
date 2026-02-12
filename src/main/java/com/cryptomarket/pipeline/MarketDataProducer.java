package com.cryptomarket.pipeline;

import com.cryptomarket.config.KafkaConfig;
import com.cryptomarket.domain.market.Candle;
import com.cryptomarket.domain.market.Ticker;
import com.cryptomarket.domain.market.Trade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class MarketDataProducer {

    private static final Logger log = LoggerFactory.getLogger(MarketDataProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public MarketDataProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendTicker(Ticker ticker) {
        String key = ticker.exchange().name() + ":" + ticker.pair().symbol();
        kafkaTemplate.send(KafkaConfig.TOPIC_TICKER, key, ticker)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to send ticker for {}: {}", key, ex.getMessage());
                    }
                });
    }

    public void sendTrade(Trade trade) {
        String key = trade.exchange().name() + ":" + trade.pair().symbol();
        kafkaTemplate.send(KafkaConfig.TOPIC_TRADE, key, trade)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to send trade for {}: {}", key, ex.getMessage());
                    }
                });
    }

    public void sendCandle(Candle candle) {
        String key = candle.exchange().name() + ":" + candle.pair().symbol() + ":" + candle.interval().label();
        kafkaTemplate.send(KafkaConfig.TOPIC_CANDLE, key, candle)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to send candle for {}: {}", key, ex.getMessage());
                    }
                });
    }
}
