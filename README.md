# Lab 9 – Choose the Architecture

## Scenario: Food Delivery

A customer orders a dish, and the dish price must come from the restaurant menu.

## 1. Decide: Selected Architecture Pattern

**Chosen pattern: Microservices Architecture.**

The starter program is a Monolithic application: one Spring Boot application and one controller own both the restaurant menu and the customer orders. This design does not fit the team's requirements because the Restaurant team and the Orders team need to release their work independently, the Orders part needs much more capacity during Friday evenings, and each team must control its own data.

Microservices is the best fit because the application can be divided into independently deployable services, each aligned with one team's business responsibility:

- **Restaurant Service** – owned by the Restaurant team; stores menu items and prices and exposes `GET /menu/price`.
- **Order Service** – owned by the Orders team; handles checkout and stores orders. It obtains the current item price by calling the Restaurant Service over HTTP.

### Why this pattern solves the team's problems

| Team requirement | How Microservices addresses it |
|---|---|
| Two teams work on separate parts | Each team owns a separate service and codebase/module. |
| Independent releases | Each service has its own Maven project, build, executable JAR, and runtime process. One service can be restarted or deployed without restarting the other. |
| 30× more ordering capacity on Friday | Additional Order Service instances can be started without adding Restaurant Service instances. A production deployment would place a load balancer/API gateway in front of the Order instances. |
| Each team owns its data | Menu prices are held by Restaurant Service; order records are held by Order Service. The Order Service accesses prices through the Restaurant Service API instead of reading its data directly. |

A modular monolith could improve code organization, but it would not provide the same independent deployment and independent runtime scaling required by the notes. Therefore, Microservices is the stronger choice for this scenario.

## 2. Change the Code

The original starter application is preserved in `monolith/` so its behavior can be compared with the new design.

### New structure

```text
lab9-microservices/
├── monolith/                 # Original starter application
├── restaurant-service/       # Restaurant team's service
│   └── src/main/java/com/example/restaurant/
│       ├── RestaurantApplication.java
│       └── MenuController.java
├── order-service/            # Orders team's service
│   └── src/main/java/com/example/order/
│       ├── OrderApplication.java
│       └── OrderController.java
├── check.sh                  # Calls the original and new endpoints
├── demo.sh                   # Builds and demonstrates the design
└── README.md
```

### Main code changes

1. The menu price map moved from the original `FoodController` into `MenuController` in Restaurant Service.
2. The order list and checkout endpoint moved into `OrderController` in Order Service.
3. Order Service no longer reads the menu map directly. It calls `GET /menu/price?item=...` on Restaurant Service using `RestTemplate`.
4. The services run as separate Spring Boot applications and use separate ports:

| Service | Default port | Responsibility | Endpoint |
|---|---:|---|---|
| Original Monolith | 8080 | Menu and orders together | `/menu/price`, `/orders` |
| Restaurant Service | 8081 | Menu and prices | `GET /menu/price?item=pizza` |
| Order Service | 8082 | Checkout and orders | `POST /orders?customer=ahmed&item=pizza` |

Order Service uses a 2-second connection timeout and read timeout for its menu request. If Restaurant Service cannot be reached, checkout returns HTTP `503 Service Unavailable` rather than waiting indefinitely.

## 3. Prove It

### Run the demonstration

Requirements: Java 17 or newer, Maven, Bash, and `curl`.

From this directory, run:

```bash
chmod +x demo.sh check.sh
./demo.sh
```

The script builds the three Maven projects, starts the original application and the two services, compares the old and new endpoint behavior, starts a second Order Service instance, restarts Order Service while Restaurant Service remains running, and demonstrates the response when Restaurant Service is unavailable.

### Evidence provided by the demo

| Requirement | Demonstration | What it proves |
|---|---|---|
| Same behavior | `check.sh` sends the same menu and order requests to the monolith and the new services; `diff` compares the outputs. | For the tested requests, the endpoint responses remain the same. |
| Independent release | The script stops and restarts Order Service while Restaurant Service remains available. | The two services are separate processes; Order Service can be restarted independently. |
| Independent scaling | The script starts a second Order Service instance on port 8083 while keeping one Restaurant Service instance on port 8081. | More Order instances can be run without adding Restaurant instances. |
| Data ownership | Menu endpoint belongs to Restaurant Service; the Order Service does not expose `/menu/price`. | The services expose separate responsibilities and do not share the menu map directly. |
| Service failure | The script stops Restaurant Service and sends a checkout request. | Order Service responds with HTTP 503 when it cannot retrieve the menu price. |

### Expected behavior examples

- `GET /menu/price?item=pizza` returns `120.0`.
- `GET /menu/price?item=burger` returns `90.0`.
- `POST /orders?customer=ahmed&item=pizza` returns `Order for pizza costs 120.0 EGP`.
- An item not on the menu returns `Error: not on the menu` from checkout.
- If Restaurant Service is unavailable, checkout returns HTTP status `503`.

## Limitations and honest interpretation of the proof

- Starting a second Order Service instance demonstrates that the service can be replicated. The demo does **not** include a load balancer, traffic distribution, or a measured 30× load test. Those would be needed to prove that the deployed system can actually handle 30 times the traffic.
- The menu and orders are stored in memory, not in separate persistent databases. They are owned by separate services in the code, but data is lost when a process restarts. Also, each Order instance has its own in-memory order list. A production version should use persistent storage owned by each service.
- Checkout depends on Restaurant Service for the current price. If Restaurant Service is down, checkout cannot complete; this is shown by the 503 test.
- The behavior comparison covers the requests in `check.sh`; it is not an exhaustive test of every possible input or production condition.

## Conclusion

Microservices Architecture separates the Restaurant and Orders responsibilities into independently deployable and independently scalable services. The provided demo checks that the tested endpoint behavior is preserved and demonstrates independent service processes. The documented limitations distinguish what the lab demonstrates from what would still be required in a production system.
