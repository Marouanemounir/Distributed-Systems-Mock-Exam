# Examen blanc – Systèmes Distribués

Système de gestion de commandes de produits basé sur des micro-services pilotés par les
événements, respectant les patterns **CQRS** et **Event Sourcing**.

- Module : Systèmes Distribués et DevOps — Pr. Mohamed YOUSSFI
- Étudiant : Marouane Mounir — Filière II-BDCC, ENSET Mohammedia
- Rapport complet : [docs/rapport/Rapport-Examen-Blanc-Systemes-Distribues.pdf](docs/rapport/Rapport-Examen-Blanc-Systemes-Distribues.pdf)
- Conception détaillée : [docs/architecture.md](docs/architecture.md)

## Architecture

```mermaid
flowchart LR
    NG[Angular :4200] -- OIDC / PKCE --> KC[Keycloak :8180]
    NG -- REST + JWT, SSE --> GW[Gateway :8888]
    GW --> CUS[customer-service :8081]
    GW --> INV[inventory-service :8082]
    GW --> ORD[order-service :8083]
    GW --> AN[analytics-service :8084]
    CUS & INV & ORD -- commandes / événements / requêtes --> AX[(Axon Server<br/>Event Store)]
    CUS & INV & ORD --- DB[(MySQL<br/>bases de lecture)]
    ORD -- orders-topic --> KF[(Kafka)]
    KF -- Kafka Streams 5 s --> AN
    GW & CUS & INV & ORD & AN -.-> DS[Eureka :8761]
    GW & CUS & INV & ORD & AN -.-> CS[Config :9999]
```

Chaque micro-service fonctionnel est découpé en deux parties indépendantes :

| Partie | Rôle | Packages |
|--------|------|----------|
| **Command** | reçoit les intentions, applique les règles métier dans un agrégat Axon et produit des événements stockés dans l'Event Store | `command.aggregates`, `command.controllers`, `command.dtos`, `command.exceptions` |
| **Query** | projette les événements dans une base MySQL et répond aux requêtes via le bus de requêtes | `query.entities`, `query.repositories`, `query.handlers`, `query.controllers` |

Le module `core-api` contient les commandes, événements, requêtes et DTOs partagés (records Java immuables).

### Flux d'une commande

1. `POST /commands/orders` → `OrderCommandService` interroge `customer-service` et `inventory-service`
   via le **bus de requêtes Axon** (client existant, produit disponible, stock suffisant, prix du catalogue).
2. `CreateOrderCommand` → `OrderAggregate` → `OrderCreatedEvent` (Event Store).
3. L'événement est consommé par :
   - la projection `orders-projection` (base `orders_db`) ;
   - `OrderStockHandler` d'inventory-service → `DecreaseProductStockCommand` (passage en `OUT_OF_STOCK` à 0) ;
   - `OrderKafkaPublisher` → topic Kafka `orders-topic`.
4. `analytics-service` agrège le topic avec Kafka Streams sur des fenêtres de **5 secondes**
   (nombre et total des commandes) et pousse le résultat au front en **SSE**.

## Technologies

| Domaine | Choix |
|---------|-------|
| Langage / framework | Java 21, Spring Boot 3.5.16, Spring Cloud 2025.0.3 |
| CQRS / Event Sourcing | Axon Framework 4.10.3, Axon Server 2026.1 |
| Messaging / streaming | Apache Kafka 3.9 (KRaft), Spring Cloud Stream, Kafka Streams |
| Persistance | MySQL 8.4 (une base de lecture par service) |
| Services techniques | Eureka, Spring Cloud Config (profil native), Spring Cloud Gateway |
| Sécurité | Keycloak 26.4, OAuth2 / OIDC, Spring Security Resource Server (JWT) |
| Frontend | Angular 21 (standalone, signals, zoneless), Bootstrap 5, Chart.js, keycloak-angular |
| Déploiement | Docker, Docker Compose |

## Services et ports

| Service | Port | Nom Eureka |
|---------|------|-----------|
| discovery-service | 8761 | — |
| config-service | 9999 | CONFIG-SERVICE |
| gateway-service | 8888 | GATEWAY-SERVICE |
| customer-service | 8081 | CUSTOMER-SERVICE |
| inventory-service | 8082 | INVENTORY-SERVICE |
| order-service | 8083 | ORDER-SERVICE |
| analytics-service | 8084 | ANALYTICS-SERVICE |
| angular-front | 4200 | — |
| Keycloak | 8180 (→ 8080 conteneur) | — |
| Axon Server | 8024 (UI), 8124 (gRPC) | — |
| Kafka | 9092 (hôte), 29092 (réseau Docker) | — |
| MySQL | 3306 | — |

## Lancer avec Docker

```bash
./mvnw clean package -DskipTests
docker compose up -d --build
docker compose ps
```

Puis ouvrir <http://localhost:4200> et se connecter :

| Utilisateur | Mot de passe | Rôles |
|-------------|--------------|-------|
| `admin` | `1234` | ADMIN, USER |
| `user1` | `1234` | USER |

Console Keycloak : <http://localhost:8180> (admin / admin), Axon Server : <http://localhost:8024>,
Eureka : <http://localhost:8761>.

## Lancer en local (développement)

```bash
docker compose up -d mysql axon-server kafka keycloak
./mvnw clean install -DskipTests
./scripts/start-local.sh          # Discovery -> Config -> services -> Gateway
cd angular-front && npm install && npx ng serve
```

## Endpoints principaux (via la Gateway)

| Méthode | URL | Rôle |
|---------|-----|------|
| GET | `/CUSTOMER-SERVICE/queries/customers` | USER |
| POST / PUT / DELETE | `/CUSTOMER-SERVICE/commands/customers[/{id}]` | ADMIN |
| GET | `/INVENTORY-SERVICE/queries/products`, `/queries/categories` | USER |
| POST | `/INVENTORY-SERVICE/commands/products`, `/commands/categories`, `/commands/products/{id}/stock` | ADMIN |
| PUT | `/INVENTORY-SERVICE/commands/products/{id}/state` | ADMIN |
| GET | `/ORDER-SERVICE/queries/orders[/{id}]`, `/queries/orders/customer/{id}` | USER |
| POST | `/ORDER-SERVICE/commands/orders` | USER |
| PUT | `/ORDER-SERVICE/commands/orders/{id}/status` | ADMIN |
| GET | `/{SERVICE}/commands/{resource}/events/{id}` (lecture de l'Event Store) | ADMIN |
| GET (SSE) | `/ANALYTICS-SERVICE/analytics/stream?access_token=...` | USER |
| GET | `/ANALYTICS-SERVICE/analytics/history?seconds=60` | USER |

Des exemples prêts à l'emploi se trouvent dans [http/](http/). Pour générer du trafic :

```bash
./scripts/simulate-orders.sh 50 http://localhost:8888/ORDER-SERVICE <token>
```

## Tests

```bash
./mvnw test
```

- `CustomerAggregateTest`, `ProductAggregateTest`, `OrderAggregateTest` : fixtures Axon
  (given événements / when commande / expect événements ou exception).
- `OrderAnalyticsStreamTest` : topologie Kafka Streams testée avec `TopologyTestDriver`.

## Captures

Voir [docs/screenshots/](docs/screenshots/) et le rapport PDF.

## Pistes d'amélioration

- Saga Axon pour annuler la réservation de stock quand une commande est annulée ou quand une ligne échoue.
- Snapshots d'agrégats et rejeu des projections (`@ResetHandler` déjà en place).
- Découper physiquement chaque service en deux déployables (command / query) pour les mettre à l'échelle séparément.
- Tracing distribué (Micrometer Tracing + Zipkin) et circuit breakers sur la Gateway.
