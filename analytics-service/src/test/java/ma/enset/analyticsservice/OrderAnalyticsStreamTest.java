package ma.enset.analyticsservice;

import ma.enset.analyticsservice.events.OrderEvent;
import ma.enset.analyticsservice.events.OrderStats;
import ma.enset.analyticsservice.streams.OrderAnalyticsStream;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.*;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Produced;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.serializer.JsonSerde;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrderAnalyticsStreamTest {

    @Test
    void ordersAreCountedAndSummedPerFiveSecondWindow() {
        StreamsBuilder builder = new StreamsBuilder();
        KStream<String, OrderEvent> input = builder.stream("in",
                Consumed.with(Serdes.String(), new JsonSerde<>(OrderEvent.class)));
        new OrderAnalyticsStream().ordersAnalytics().apply(input)
                .to("out", Produced.with(Serdes.String(), new JsonSerde<>(OrderStats.class)));

        try (TopologyTestDriver driver = new TopologyTestDriver(builder.build())) {
            TestInputTopic<String, OrderEvent> in = driver.createInputTopic("in",
                    Serdes.String().serializer(), new JsonSerde<>(OrderEvent.class).serializer());
            TestOutputTopic<String, OrderStats> out = driver.createOutputTopic("out",
                    Serdes.String().deserializer(), new JsonSerde<>(OrderStats.class).deserializer());

            Instant t0 = Instant.parse("2026-12-07T10:00:00Z");
            in.pipeInput("o1", new OrderEvent("o1", "C1", "CREATED", 1, 100, 0), t0);
            in.pipeInput("o2", new OrderEvent("o2", "C1", "CREATED", 1, 50, 0), t0.plusSeconds(2));
            in.pipeInput("o3", new OrderEvent("o3", "C2", "CREATED", 1, 10, 0), t0.plusSeconds(6));

            List<OrderStats> results = out.readValuesToList();
            OrderStats firstWindow = results.get(1);
            assertThat(firstWindow.getCount()).isEqualTo(2);
            assertThat(firstWindow.getTotal()).isEqualTo(150.0);
            OrderStats secondWindow = results.get(2);
            assertThat(secondWindow.getCount()).isEqualTo(1);
            assertThat(secondWindow.getWindowStart()).isEqualTo(t0.plusSeconds(5).toEpochMilli());
        }
    }
}
