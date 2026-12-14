# Lab 9 Submission Report – Food Delivery

## 1. Architecture decision

**Selected pattern: Microservices Architecture.**

The starter code is a monolith because menu management and order checkout are implemented in one Spring Boot application and one controller. The team notes require two teams to release independently, the ordering component to scale separately during Friday evenings, and each team to own its data. Microservices addresses these needs by splitting the system into a Restaurant Service and an Order Service.

The Restaurant Service owns menu items and prices. The Order Service owns checkout and order records. When a customer orders a dish, the Order Service requests the dish price from the Restaurant Service through its HTTP API.

## 2. Code changes

- Preserved the original starter application in `monolith/` for comparison.
- Created `restaurant-service/` with `RestaurantApplication` and `MenuController`.
- Created `order-service/` with `OrderApplication` and `OrderController`.
- Moved menu-price data and `GET /menu/price` to Restaurant Service.
- Moved order handling and `POST /orders` to Order Service.
- Added HTTP communication from Order Service to Restaurant Service using `RestTemplate`.
- Added 2-second connection/read timeouts and return HTTP 503 when the menu service is unavailable.

## 3. Proof

Run `./demo.sh` after installing Java 17+, Maven, Bash, and curl.

The demonstration:

1. Builds the monolith and both services separately.
2. Sends the same test requests to the old and new implementations and compares their outputs using `diff`.
3. Starts a second Order Service instance while keeping one Restaurant Service instance running.
4. Restarts Order Service while checking that Restaurant Service remains available.
5. Checks that Order Service does not provide the menu endpoint.
6. Stops Restaurant Service and checks that checkout returns HTTP 503.

The demo demonstrates separate processes and the ability to start another Order instance. It does not measure a 30× traffic increase or provide a load balancer. The current implementation also stores data in memory rather than persistent, separate databases. These are limitations, not claims of completed production features.

## Conclusion

The Microservices design better matches the team's release, scaling, and data-ownership requirements while preserving the tested menu and checkout responses of the starter program.
