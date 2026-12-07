package ma.enset.analyticsservice.streams;

import lombok.extern.slf4j.Slf4j;
import ma.enset.analyticsservice.events.OrderEvent;
import ma.enset.analyticsservice.events.OrderStats;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.kstream.*;
import org.apache.kafka.streams.state.WindowStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.serializer.JsonSerde;

import java.time.Duration;
import java.util.function.Function;

@Configuration
@Slf4j
public class OrderAnalyticsStream {

    public static final String STATS_STORE = "orders-stats-store";
    public static final String ALL_ORDERS_KEY = "orders";
    public static final Duration WINDOW = Duration.ofSeconds(5);

    /**
     * orders-topic -> fenetre glissante de 5 s -> (nombre, total) -> orders-analytics-topic.
     * Toutes les commandes sont regroupees sous une meme cle pour obtenir un agregat global.
     */
    @Bean
    public Function<KStream<String, OrderEvent>, KStream<String, OrderStats>> ordersAnalytics() {
        return input -> input
                .filter((key, order) -> order != null)
                .map((key, order) -> KeyValue.pair(ALL_ORDERS_KEY, order.total()))
                .groupByKey(Grouped.with(Serdes.String(), Serdes.Double()))
                .windowedBy(TimeWindows.ofSizeWithNoGrace(WINDOW))
                .aggregate(OrderStats::new,
                        (key, total, stats) -> stats.add(total),
                        Materialized.<String, OrderStats, WindowStore<Bytes, byte[]>>as(STATS_STORE)
                                .withKeySerde(Serdes.String())
                                .withValueSerde(new JsonSerde<>(OrderStats.class)))
                .toStream()
                .map((windowedKey, stats) -> {
                    stats.setWindowStart(windowedKey.window().start());
                    stats.setWindowEnd(windowedKey.window().end());
                    return KeyValue.pair(windowedKey.key(), stats);
                })
                .peek((key, stats) -> log.info("Window [{} - {}] : {} orders, total {}",
                        stats.getWindowStart(), stats.getWindowEnd(), stats.getCount(), stats.getTotal()));
    }
}
