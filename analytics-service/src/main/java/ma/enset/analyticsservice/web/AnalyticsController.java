package ma.enset.analyticsservice.web;

import lombok.AllArgsConstructor;
import ma.enset.analyticsservice.events.OrderStats;
import ma.enset.analyticsservice.streams.OrderAnalyticsStream;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.errors.InvalidStateStoreException;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyWindowStore;
import org.apache.kafka.streams.state.WindowStoreIterator;
import org.springframework.cloud.stream.binder.kafka.streams.InteractiveQueryService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/analytics")
@AllArgsConstructor
public class AnalyticsController {

    private final InteractiveQueryService interactiveQueryService;

    /** Statistiques de la fenetre courante (5 s), poussees chaque seconde au navigateur (SSE). */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<OrderStats> stream() {
        return Flux.interval(Duration.ofSeconds(1)).map(seq -> currentWindow());
    }

    /** Historique des fenetres sur les N dernieres secondes. */
    @GetMapping("/history")
    public List<OrderStats> history(@RequestParam(defaultValue = "60") int seconds) {
        List<OrderStats> result = new ArrayList<>();
        Instant now = Instant.now();
        try (WindowStoreIterator<OrderStats> it = store()
                .fetch(OrderAnalyticsStream.ALL_ORDERS_KEY, now.minusSeconds(seconds), now)) {
            while (it.hasNext()) {
                KeyValue<Long, OrderStats> kv = it.next();
                OrderStats s = kv.value;
                result.add(new OrderStats(s.getCount(), s.getTotal(), kv.key,
                        kv.key + OrderAnalyticsStream.WINDOW.toMillis()));
            }
        } catch (InvalidStateStoreException e) {
            // la topologie n'est pas encore RUNNING
        }
        return result;
    }

    /** Derniere fenetre de 5 s ayant recu des commandes (vide si aucune commande recente). */
    private OrderStats currentWindow() {
        long windowMs = OrderAnalyticsStream.WINDOW.toMillis();
        Instant now = Instant.now();
        long start = now.toEpochMilli() - now.toEpochMilli() % windowMs;
        OrderStats latest = new OrderStats(0, 0, start, start + windowMs);
        try (WindowStoreIterator<OrderStats> it = store()
                .fetch(OrderAnalyticsStream.ALL_ORDERS_KEY, now.minusMillis(windowMs), now)) {
            while (it.hasNext()) {
                KeyValue<Long, OrderStats> kv = it.next();
                latest = new OrderStats(kv.value.getCount(), kv.value.getTotal(), kv.key, kv.key + windowMs);
            }
        } catch (InvalidStateStoreException e) {
            // la topologie n'est pas encore RUNNING : on renvoie une fenetre vide
        }
        return latest;
    }

    private ReadOnlyWindowStore<String, OrderStats> store() {
        return interactiveQueryService.getQueryableStore(OrderAnalyticsStream.STATS_STORE,
                QueryableStoreTypes.windowStore());
    }
}
