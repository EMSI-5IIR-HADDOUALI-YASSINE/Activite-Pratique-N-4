package ma.emsi.kafka.web;

import ma.emsi.kafka.events.PageEvent;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.kstream.Windowed;
import org.apache.kafka.streams.state.KeyValueIterator;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyWindowStore;
import org.springframework.cloud.stream.binder.kafka.streams.InteractiveQueryService;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@RestController
public class PageEventController {

    private final StreamBridge streamBridge;
    private final InteractiveQueryService interactiveQueryService;
    private final Random random = new Random();

    public PageEventController(StreamBridge streamBridge, InteractiveQueryService interactiveQueryService) {
        this.streamBridge = streamBridge;
        this.interactiveQueryService = interactiveQueryService;
    }

    /**
     * 1) Service PRODUCER via REST : publie un PageEvent dans le topic choisi.
     * Exemple : GET http://localhost:8080/publish/T2/P1
     */
    @GetMapping("/publish/{topic}/{name}")
    public PageEvent publish(@PathVariable String topic, @PathVariable String name) {
        PageEvent event = new PageEvent(name,
                random.nextDouble() > 0.5 ? "U1" : "U2",
                new Date(),
                10 + random.nextInt(10000));
        streamBridge.send(topic, event);
        return event;
    }

    /**
     * 4) Résultats du Stream Data Analytics en temps réel (Server-Sent Events).
     * Chaque seconde : nombre de visites par page dans la fenêtre Kafka Streams la plus récente (5 s).
     * Paramètre optionnel ?name=P1 pour ne suivre qu'une page.
     */
    @GetMapping(path = "/analytics", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Map<String, Long>> analytics(@RequestParam(required = false) String name) {
        return Flux.interval(Duration.ofSeconds(1)).map(seq -> {
            Map<String, Long> stringLongMap = new HashMap<>();
            try {
                ReadOnlyWindowStore<String, Long> windowStore = interactiveQueryService
                        .getQueryableStore("count-store", QueryableStoreTypes.windowStore());
                Instant now = Instant.now();
                Instant from = now.minusSeconds(5);
                if (name != null && !name.isBlank()) {
                    try (var it = windowStore.fetch(name, from, now)) {
                        while (it.hasNext()) {
                            stringLongMap.put(name, it.next().value);
                        }
                    }
                } else {
                    try (KeyValueIterator<Windowed<String>, Long> it = windowStore.fetchAll(from, now)) {
                        while (it.hasNext()) {
                            KeyValue<Windowed<String>, Long> next = it.next();
                            stringLongMap.put(next.key.key(), next.value);
                        }
                    }
                }
            } catch (Exception e) {
                // Le store n'est pas encore prêt (démarrage de Kafka Streams) : on renvoie une map vide.
            }
            return stringLongMap;
        });
    }
}
