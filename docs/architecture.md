# Conception du système

## 1. Besoin reformulé

- Un **client** (nom, adresse, email, téléphone) passe des **commandes**.
- Un **produit** (nom, prix, quantité en stock, état) appartient à une **catégorie** (nom, description).
  États possibles : `AVAILABLE` (Disponible), `OUT_OF_STOCK` (Rupture), `IN_PRODUCTION` (Production),
  `DISCONTINUED` (Abandon).
- Une **commande** concerne un client et contient plusieurs **lignes** ; chaque ligne concerne un produit
  (quantité, prix unitaire, remise). Une commande a une date, une date de livraison, une adresse de
  livraison et un statut : `CREATED`, `ACTIVATED`, `CANCELLED`, `IN_PREPARATION`, `SHIPPED`, `DELIVERED`.

Règles métier retenues :

| Règle | Où elle est vérifiée |
|-------|----------------------|
| Une commande ne peut être créée que pour un client existant | `order-service` (requête Axon vers `customer-service`) |
| Un produit commandé doit être `AVAILABLE` avec un stock suffisant | `order-service` (requête Axon vers `inventory-service`) |
| Le prix unitaire d'une ligne est celui du catalogue, pas celui envoyé par le client | `order-service` |
| La remise est comprise entre 0 et 100 % | `OrderAggregate` |
| Les transitions de statut suivent `CREATED → ACTIVATED → IN_PREPARATION → SHIPPED → DELIVERED`, l'annulation n'est possible qu'avant l'expédition | `OrderAggregate` |
| Le stock est décrémenté quand une commande est créée ; à 0 le produit passe en `OUT_OF_STOCK` | `ProductAggregate` (réaction à `OrderCreatedEvent`) |
| Prix > 0, quantité ≥ 0 | `ProductAggregate` |

## 2. Architecture technique

Chaque micro-service fonctionnel est découpé en deux parties indépendantes :

- **partie Command** : contrôleur REST → `CommandGateway` → Agrégat Axon (fonction de décision +
  fonction d'évolution) → événements stockés dans l'**Event Store d'Axon Server** ;
- **partie Query** : `@EventHandler` (projection) → base de lecture **MySQL** → `@QueryHandler` →
  contrôleur REST via `QueryGateway`.

Les deux parties ne partagent aucune classe : elles communiquent uniquement par les événements
définis dans le module partagé `core-api`.

```mermaid
flowchart LR
    subgraph Clients
        NG[Angular front<br/>:4200]
    end

    KC[Keycloak<br/>OAuth2 / OIDC<br/>:8080]
    GW[Gateway Service<br/>Spring Cloud Gateway<br/>:8888]
    DS[Discovery Service<br/>Eureka<br/>:8761]
    CS[Config Service<br/>Spring Cloud Config<br/>:9999]
    REPO[(config-repo)]

    subgraph CUS[customer-service :8081]
        CUSC[Command side<br/>CustomerAggregate]
        CUSQ[Query side<br/>projection]
    end
    subgraph INV[inventory-service :8082]
        INVC[Command side<br/>Product / Category aggregates]
        INVQ[Query side<br/>projection]
    end
    subgraph ORD[order-service :8083]
        ORDC[Command side<br/>OrderAggregate]
        ORDQ[Query side<br/>projection + Kafka publisher]
    end
    AN[analytics-service<br/>Kafka Streams<br/>:8084]

    AX[(Axon Server<br/>Event Store + Command/Query/Event bus<br/>:8024 / :8124)]
    KF[(Kafka broker<br/>:9092)]
    DB1[(MySQL<br/>customers_db)]
    DB2[(MySQL<br/>inventory_db)]
    DB3[(MySQL<br/>orders_db)]

    NG -- login PKCE --> KC
    NG -- REST + JWT / SSE --> GW
    GW --> CUS & INV & ORD & AN
    GW -. lb:// .-> DS
    CUS & INV & ORD & AN & GW -. register .-> DS
    CUS & INV & ORD & AN & GW -. config .-> CS
    CS --- REPO

    CUSC & INVC & ORDC -- commands / events --> AX
    AX -- events --> CUSQ & INVQ & ORDQ
    AX -- OrderCreatedEvent --> INVC
    ORDC -- queries --> AX
    CUSQ --- DB1
    INVQ --- DB2
    ORDQ --- DB3
    ORDQ -- orders topic --> KF
    KF -- KStream 5s window --> AN
    CUS & INV & ORD & AN -. JWT check (JWK) .-> KC
```

### Services et ports

| Service | Port | Nom Eureka | Rôle |
|---------|------|-----------|------|
| discovery-service | 8761 | — | Annuaire Eureka |
| config-service | 9999 | CONFIG-SERVICE | Configuration centralisée (`config-repo/`) |
| gateway-service | 8888 | GATEWAY-SERVICE | Point d'entrée unique, CORS, routage `lb://` |
| customer-service | 8081 | CUSTOMER-SERVICE | Clients (CQRS/ES) |
| inventory-service | 8082 | INVENTORY-SERVICE | Catégories et produits (CQRS/ES) |
| order-service | 8083 | ORDER-SERVICE | Commandes (CQRS/ES) + publication Kafka |
| analytics-service | 8084 | ANALYTICS-SERVICE | Kafka Streams : nombre et total des commandes / 5 s |
| Keycloak | 8080 | — | Serveur d'autorisation OAuth2 / OIDC |
| Axon Server | 8024 (UI) / 8124 (gRPC) | — | Event Store, bus de commandes, requêtes, événements |
| Kafka | 9092 | — | Broker pour l'analytique temps réel |
| MySQL | 3306 | — | Bases de lecture (une par service) + token store Axon |
| angular-front | 4200 | — | Interface utilisateur |

### Choix de communication

| Interaction | Mode | Justification |
|-------------|------|---------------|
| Front → services | REST via la Gateway, JWT Bearer | point d'entrée unique, CORS centralisé |
| Commande → agrégat | Command bus Axon | routage par `@TargetAggregateIdentifier`, même si l'agrégat est dans un autre nœud |
| Agrégat → projections | Event bus Axon (événements persistés) | Event Sourcing : l'Event Store est la source de vérité |
| order-service → customer / inventory | Query bus Axon (`GetCustomerByIdQuery`, `GetProductByIdQuery`) | validation sans couplage HTTP entre services |
| order-service → inventory-service (stock) | Événement `OrderCreatedEvent` → `DecreaseProductStockCommand` | chorégraphie, pas d'appel synchrone |
| order-service → analytics-service | Topic Kafka `orders-topic` | flux de données pour le traitement en continu |
| analytics-service → front | Server-Sent Events | mise à jour du tableau de bord toutes les secondes |

## 3. Diagramme de classes global

```mermaid
classDiagram
    direction LR

    class Customer {
        String id
        String name
        String address
        String email
        String phone
    }

    class Category {
        String id
        String name
        String description
    }

    class Product {
        String id
        String name
        double price
        int quantity
        ProductState state
    }

    class ProductState {
        <<enumeration>>
        AVAILABLE
        OUT_OF_STOCK
        IN_PRODUCTION
        DISCONTINUED
    }

    class Order {
        String id
        Instant orderDate
        LocalDate deliveryDate
        String deliveryAddress
        OrderStatus status
        String customerId
        double total()
    }

    class OrderLine {
        Long id
        String productId
        String productName
        int quantity
        double unitPrice
        double discount
        double amount()
    }

    class OrderStatus {
        <<enumeration>>
        CREATED
        ACTIVATED
        CANCELLED
        IN_PREPARATION
        SHIPPED
        DELIVERED
    }

    Category "1" --> "*" Product : contient
    Product --> ProductState
    Customer "1" ..> "*" Order : passe (référence par id)
    Order "1" *-- "1..*" OrderLine : lignes
    OrderLine "*" ..> "1" Product : concerne (référence par id)
    Order --> OrderStatus
```

Les relations en pointillés traversent deux micro-services : elles sont représentées par
l'identifiant (`customerId`, `productId`) et jamais par une clé étrangère entre bases.

### Messages CQRS (module `core-api`)

```mermaid
classDiagram
    direction TB
    class CreateCustomerCommand
    class UpdateCustomerCommand
    class DeleteCustomerCommand
    class CustomerCreatedEvent
    class CustomerUpdatedEvent
    class CustomerDeletedEvent

    class CreateCategoryCommand
    class CreateProductCommand
    class UpdateProductCommand
    class AddProductStockCommand
    class DecreaseProductStockCommand
    class ChangeProductStateCommand
    class CategoryCreatedEvent
    class ProductCreatedEvent
    class ProductUpdatedEvent
    class ProductStockIncreasedEvent
    class ProductStockDecreasedEvent
    class ProductStateChangedEvent

    class CreateOrderCommand
    class ChangeOrderStatusCommand
    class OrderCreatedEvent
    class OrderStatusChangedEvent

    CreateCustomerCommand ..> CustomerCreatedEvent
    UpdateCustomerCommand ..> CustomerUpdatedEvent
    DeleteCustomerCommand ..> CustomerDeletedEvent
    CreateCategoryCommand ..> CategoryCreatedEvent
    CreateProductCommand ..> ProductCreatedEvent
    UpdateProductCommand ..> ProductUpdatedEvent
    AddProductStockCommand ..> ProductStockIncreasedEvent
    DecreaseProductStockCommand ..> ProductStockDecreasedEvent
    ChangeProductStateCommand ..> ProductStateChangedEvent
    CreateOrderCommand ..> OrderCreatedEvent
    ChangeOrderStatusCommand ..> OrderStatusChangedEvent
    OrderCreatedEvent ..> DecreaseProductStockCommand : déclenche (inventory-service)
```
