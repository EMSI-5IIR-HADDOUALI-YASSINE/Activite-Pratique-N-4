package ma.emsi.kafka.handlers;

import ma.emsi.kafka.events.PageEvent;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.TimeWindows;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Date;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

@Component
public class PageEventHandler {

    private final Random random = new Random();

    /**
     * 2) Service CONSUMER : lit les PageEvent du topic T2.
     */
    @Bean
    public Consumer<PageEvent> pageEventConsumer() {
        return input -> {
            System.out.println("**********************");
            System.out.println("Consumer reçu : " + input);
            System.out.println("**********************");
        };
    }

    /**
     * 3) Service SUPPLIER : produit un PageEvent aléatoire toutes les 200 ms dans le topic T3.
     */
    @Bean
    public Supplier<PageEvent> pageEventSupplier() {
        return () -> new PageEvent(
                random.nextDouble() > 0.5 ? "P1" : "P2",
                random.nextDouble() > 0.5 ? "U1" : "U2",
                new Date(),
                10 + random.nextInt(10000));
    }

    /**
     * 4) Service DATA ANALYTICS (Kafka Streams) :
     * T3 -> filtre durée > 100 ms -> clé = nom de page -> comptage par fenêtre de 5 s -> T4.
     * Le comptage est matérialisé dans le store "count-store", interrogé par /analytics.
     */
    @Bean
    public Function<KStream<String, PageEvent>, KStream<String, Long>> kStreamFunction() {
        return input -> input
                .filter((k, v) -> v.duration() > 100)
                .map((k, v) -> new KeyValue<>(v.name(), 0L))
                .groupByKey(Grouped.with(Serdes.String(), Serdes.Long()))
                .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofSeconds(5)))
                .count(Materialized.as("count-store"))
                .toStream()
                .map((k, v) -> new KeyValue<>(k.key(), v));
    }
}
