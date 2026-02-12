package com.cryptomarket.pipeline;

import com.cryptomarket.config.KafkaConfig;
import com.cryptomarket.domain.market.Candle;
import com.cryptomarket.domain.market.Ticker;
import com.cryptomarket.domain.market.Trade;
import com.cryptomarket.storage.cache.TickerCacheRepository;
import com.cryptomarket.storage.entity.CandleEntity;
import com.cryptomarket.storage.entity.TickerSnapshotEntity;
import com.cryptomarket.storage.repository.CandleRepository;
import com.cryptomarket.storage.repository.TickerSnapshotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class MarketDataConsumer {

    private static final Logger log = LoggerFactory.getLogger(MarketDataConsumer.class);

    private final TickerCacheRepository tickerCache;
    private final CandleRepository candleRepository;
    private final TickerSnapshotRepository tickerSnapshotRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public MarketDataConsumer(TickerCacheRepository tickerCache,
                               CandleRepository candleRepository,
                               TickerSnapshotRepository tickerSnapshotRepository,
                               SimpMessagingTemplate messagingTemplate) {
        this.tickerCache = tickerCache;
        this.candleRepository = candleRepository;
        this.tickerSnapshotRepository = tickerSnapshotRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @KafkaListener(topics = KafkaConfig.TOPIC_TICKER, groupId = "market-data-consumer")
    public void onTicker(Ticker ticker) {
        log.debug("Received ticker: {} {} @ {}", ticker.exchange(), ticker.pair(), ticker.price());

        tickerCache.save(ticker);

        tickerSnapshotRepository.save(new TickerSnapshotEntity(
                ticker.exchange().name(),
                ticker.pair().base(),
                ticker.pair().quote(),
                ticker.price(),
                ticker.volume24h(),
                ticker.high24h(),
                ticker.low24h(),
                ticker.changePercent24h(),
                ticker.timestamp()
        ));

        messagingTemplate.convertAndSend(
                "/topic/ticker/" + ticker.pair().symbol(),
                ticker
        );
    }

    @KafkaListener(topics = KafkaConfig.TOPIC_TRADE, groupId = "market-data-consumer")
    public void onTrade(Trade trade) {
        log.debug("Received trade: {} {} {} @ {}", trade.exchange(), trade.pair(), trade.tradeId(), trade.price());

        messagingTemplate.convertAndSend(
                "/topic/trade/" + trade.exchange().name().toLowerCase() + "/" + trade.pair().symbol(),
                trade
        );
    }

    @KafkaListener(topics = KafkaConfig.TOPIC_CANDLE, groupId = "market-data-consumer")
    public void onCandle(Candle candle) {
        log.debug("Received candle: {} {} {} @ {}", candle.exchange(), candle.pair(), candle.interval(), candle.openTime());

        candleRepository.save(new CandleEntity(
                candle.exchange().name(),
                candle.pair().base(),
                candle.pair().quote(),
                candle.interval().label(),
                candle.openTime(),
                candle.open(),
                candle.high(),
                candle.low(),
                candle.close(),
                candle.volume()
        ));
    }
}
