# Food Delivery — Microservices Architecture

A refactoring of the original `FoodApp.java` starter code into two independently deployable Spring Boot services.

## 1. Architecture decision

**Chosen pattern: Microservices Architecture**

The scenario has two business capabilities owned by two separate teams:

- **Restaurant Service** owns restaurant menus and prices.
- **Orders Service** owns checkout and customer orders.

Microservices is suitable because the requirements explicitly call for:

1. **Independent deployment** — each team releases its service on its own schedule.
2. **Independent scaling** — Orders can scale horizontally during Friday evening peaks without scaling Restaurant by the same amount.
3. **Independent data ownership** — each service owns its own database and does not access the other service's tables.
4. **Loose coupling** — Orders retrieves a menu price through Restaurant's HTTP API, not by reading Restaurant's database.

A single monolithic application would make independent deployment and scaling harder. Event-driven messaging is not required for this checkout flow because Orders needs the current menu price before it can confirm the order.

## 2. Architecture diagram

```mermaid
flowchart LR
    C[Customer] -->|POST /orders| OC

    subgraph ORD[Orders Service - Team 2]
      OC[OrderController]
      OS[OrderService]
      RC[RestaurantClient]
      OR[OrderRepository]
      ODB[(Orders Database)]
      OC --> OS
      OS --> RC
      OS --> OR
      OR --> ODB
    end

    RC -->|HTTP GET /menu/price?item=...| RCTRL

    subgraph REST[Restaurant Service - Team 1]
      RCTRL[RestaurantController]
      RS[RestaurantService]
      MR[MenuItemRepository]
      RDB[(Restaurant Database)]
      RCTRL --> RS
      RS --> MR
      MR --> RDB
    end
```

## 3. Important ownership rule

Orders Service **never** connects to Restaurant Database.

The checkout flow is:

1. Customer sends `POST /orders` to Orders Service.
2. Orders Service calls Restaurant Service using `GET /menu/price?item=pizza`.
3. Restaurant Service reads the price from its own database and returns it.
4. Orders Service saves the order and a **price snapshot** in its own database.
5. Orders Service returns the same success message format as the starter code.

The price snapshot is important: if the restaurant changes the menu price later, an existing order must retain the price charged at the time it was placed.

## 4. Projects

```text
food-delivery-microservices/
├── restaurant-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
└── orders-service/
    ├── pom.xml
    ├── Dockerfile
    └── src/
```

Each folder is a separate Maven / Spring Boot application and can be built and deployed independently.

Each service uses its own database:
- Restaurant Service: `restaurant_db`
- Orders Service: `orders_db`

For quick local development, each service defaults to its own separate in-memory H2 database.
For Docker deployment, Docker Compose supplies two separate MySQL 8 databases.

## 5. Run locally (Java 17 + Maven)

Open two terminals.

### Terminal 1 — Restaurant Service

```bash
cd restaurant-service
mvn spring-boot:run
```

Runs on `http://localhost:8081`.

### Terminal 2 — Orders Service

```bash
cd orders-service
mvn spring-boot:run
```

Runs on `http://localhost:8082`.

The default local configuration uses H2. Each service has its own H2 database.

## 6. Run with Docker and two MySQL databases

From the root folder:

```bash
docker compose up --build
```

This starts:
- `restaurant-db` — MySQL database owned by Restaurant Service.
- `orders-db` — a different MySQL database owned by Orders Service.
- `restaurant-service` — port 8081.
- `orders-service` — port 8082.

Stop everything:

```bash
docker compose down
```

Stop and remove the database volumes as well (this deletes the local Docker database data):

```bash
docker compose down -v
```

## 7. API examples

Use `curl.exe` on Windows PowerShell, or `curl` on macOS/Linux.

### Get the menu

```bash
curl.exe "http://localhost:8081/menu"
```

### Get a dish price

```bash
curl.exe "http://localhost:8081/menu/price?item=pizza"
```

Expected response:

```text
120.00
```

### Place an order

```bash
curl.exe -X POST "http://localhost:8082/orders?customer=Ahmed&item=pizza"
```

Expected response:

```text
Order for pizza costs 120.0 EGP
```

### Try an item that is not on the menu

```bash
curl.exe -X POST "http://localhost:8082/orders?customer=Ahmed&item=sushi"
```

Expected response:

```text
Error: not on the menu
```

### List saved orders

```bash
curl.exe "http://localhost:8082/orders"
```

### Restaurant team updates a menu price

```bash
curl.exe -X PUT "http://localhost:8081/menu/pizza/price" -H "Content-Type: application/json" -d "{\"price\":135.00}"
```

Then place another order for pizza. The new order uses the updated price; previous orders retain their original price snapshot.

## 8. P2P validation against the starter code

The refactoring preserves the starter code's main business behavior and response text.

| Test case | Expected result after refactoring |
|---|---|
| Existing item `pizza` | `Order for pizza costs 120.0 EGP` |
| Existing item `burger` | `Order for burger costs 90.0 EGP` |
| Unknown item `sushi` | `Error: not on the menu` |
| Valid order | Order is saved in Orders Database |
| Restaurant price changes | New orders use the new price |
| Existing order after price change | Existing order keeps its original price |

The new implementation also handles a Restaurant Service outage with:
`Error: restaurant service unavailable`

This is an additional distributed-system failure case; the original single-process starter code did not have a network dependency.

## 9. Run automated tests

From each service folder:

```bash
mvn test
```

The Orders Service tests verify:
- Successful checkout retrieves the price and saves an order.
- An unknown menu item does not create an order.
- An unavailable Restaurant Service does not create an order.

The Restaurant Service tests verify menu price lookup and unknown-item handling.

## 10. Scaling requirement — Friday evenings

Orders Service is a separate deployable application and can run multiple instances behind a load balancer. Those instances share the Orders Service's own database. Restaurant Service can remain at a smaller capacity because it is a separate deployment.

Example operational idea:

- Restaurant Service: 1 or a small number of instances.
- Orders Service: increase replicas during Friday evening peak traffic.

The local Docker Compose file runs one instance of each service for demonstration. The Orders Service calls Restaurant before saving, and the remote call is deliberately made outside a database transaction so a slow network request does not hold an Orders database transaction open. Actual 30x horizontal scaling should be configured in the deployment platform (for example Kubernetes or a cloud container service), with a load balancer in front of Orders.

**Important design trade-off:** Every cache or replicated copy of menu prices introduces a freshness/consistency decision. This starter implementation requests the current price from Restaurant during checkout rather than silently using a stale cached price.

## 11. Why not the other patterns?

- **Layered only:** useful inside a service, but does not by itself provide independent deployment, scaling, and data ownership for the two teams.
- **Monolithic:** both teams would still be tied to one deployable application.
- **Event-Driven / Publish-Subscribe:** useful when multiple components react to events asynchronously; this checkout scenario needs the current price immediately.
- **Pipe-and-Filter:** the work is not a sequence of independent data-processing filters.
- **Client-Server:** describes a client/server interaction, but does not by itself satisfy the team's independent service and data ownership requirements.

## 12. Notes

- This is an educational implementation, not a production-ready payment system.
- No payment gateway, authentication, authorization, distributed transaction, or API gateway was added because they are outside the supplied scenario.
- Each service owns its own schema and repository.
- Do not share entity classes or database tables between the two services.
