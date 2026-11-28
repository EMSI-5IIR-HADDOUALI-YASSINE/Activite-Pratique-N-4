# Event Driven Architecture — KAFKA, Spring Cloud Stream, Kafka Streams

TP basé sur les vidéos du Pr. Mohamed YOUSSFI :
- Cours : *Event Driven Architecture - JMS et KAFKA - Concepts de base*
- Pratique : *Event Driven Architecture - Spring Cloud Streams - KAFKA - KAFKA Streams*

---

## Partie 1 — Kafka en local (binaire)

> Kafka 4.x a supprimé Zookeeper. Comme le TP demande Zookeeper, on prend **Kafka 3.9.1** (dernière version avec Zookeeper).

1. Télécharger : https://archive.apache.org/dist/kafka/3.9.1/kafka_2.13-3.9.1.tgz
2. Extraire dans un chemin **court**, par ex. `C:\kafka` (sinon Windows affiche *« The input line is too long »*).
3. Ouvrir 4 terminaux dans `C:\kafka` (scripts prêts dans `scripts/windows/`) :

```bat
:: Terminal 1 — Zookeeper
bin\windows\zookeeper-server-start.bat config\zookeeper.properties

:: Terminal 2 — Kafka server
bin\windows\kafka-server-start.bat config\server.properties

:: Terminal 3 — Consumer
bin\windows\kafka-console-consumer.bat --bootstrap-server localhost:9092 --topic T1 --from-beginning

:: Terminal 4 — Producer (taper des messages puis Entrée)
bin\windows\kafka-console-producer.bat --bootstrap-server localhost:9092 --topic T1
```

Chaque ligne tapée dans le producer s'affiche dans le consumer.

Linux / macOS : mêmes commandes avec `bin/zookeeper-server-start.sh`, `bin/kafka-server-start.sh`, etc.

---

## Partie 2 — Kafka avec Docker

Le fichier `docker-compose.yml` (racine du projet) démarre **zookeeper** et **broker**.

```bash
docker compose up -d
docker ps                       # zookeeper et broker doivent être "Up"

# Consumer (terminal 1)
docker exec -it broker kafka-console-consumer --bootstrap-server localhost:9092 --topic quickstart --from-beginning

# Producer (terminal 2)
docker exec -it broker kafka-console-producer --bootstrap-server localhost:9092 --topic quickstart

docker compose down             # arrêter
```

⚠️ N'exécutez pas la Partie 1 et la Partie 2 en même temps : les deux utilisent le port 9092.

---

## Partie 3 — Spring Cloud Stream + Kafka Streams

Spring Boot 3.4.5 · Spring Cloud 2024.0.1 · Java 21

### Architecture

```
GET /publish/T2/P1 ──StreamBridge──▶ [T2] ──▶ pageEventConsumer (affiche dans la console)

pageEventSupplier (toutes les 200 ms) ──▶ [T3] ──▶ kStreamFunction (Kafka Streams)
                                                    filter(duration > 100)
                                                    map -> clé = nom de page
                                                    groupByKey + fenêtre 5 s + count
                                                    store "count-store"
                                                         │            └──▶ [T4]
                                                         ▼
                                  GET /analytics (SSE, 1 msg/s) ──▶ index.html (graphe temps réel)
```

| Exigence du TP | Où |
|---|---|
| Producer KAFKA via REST Controller | `web/PageEventController#publish` → `GET /publish/{topic}/{name}` |
| Consumer KAFKA | `handlers/PageEventHandler#pageEventConsumer` (topic T2) |
| Supplier KAFKA | `handlers/PageEventHandler#pageEventSupplier` (topic T3, 200 ms) |
| Data Analytics Real Time (Kafka Streams) | `handlers/PageEventHandler#kStreamFunction` (T3 → T4) |
| Application Web temps réel | `static/index.html` + `GET /analytics` (Server-Sent Events, Smoothie Charts) |

### Lancer

1. Démarrer Kafka (Partie 1 **ou** Partie 2) sur `localhost:9092`.
2. Ouvrir le projet dans IntelliJ (File → Open → `pom.xml` → Open as Project) et lancer `KafkaSpringCloudStreamApplication`
   (ou `mvn spring-boot:run`).
3. Tester :
   - Producer : http://localhost:8080/publish/T2/P1 → le Consumer affiche l'événement dans la console IntelliJ.
   - Voir les messages du Supplier : `kafka-console-consumer --bootstrap-server localhost:9092 --topic T3`
   - Voir les résultats Kafka Streams dans T4 :
     ```
     kafka-console-consumer --bootstrap-server localhost:9092 --topic T4 --property print.key=true --value-deserializer org.apache.kafka.common.serialization.LongDeserializer
     ```
   - Flux analytics brut : http://localhost:8080/analytics
   - **Dashboard temps réel : http://localhost:8080/** (courbes P1 / P2 qui bougent chaque seconde)

(En Docker, préfixer les commandes console par `docker exec -it broker`.)
