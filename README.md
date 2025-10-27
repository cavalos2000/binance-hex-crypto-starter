# Binance Hex Crypto Starter

Java 21 microservices built with Spring Boot 3 (WebFlux, MongoDB, Hexagonal architecture) to interact with the **Binance Spot Testnet** and expose an AI assistant on top of Spring AI.

## Modules
- `api-gateway`: single entry point, handles Eureka discovery, and serves aggregated Swagger.
- `order-service`: signs and submits spot orders to Binance (place/test/cancel/list).
- `account-service`: retrieves balances and caches them in MongoDB.
- `marketdata-service`: proxies Binance REST + streams (SSE) for market data.
- `ai-assistant-service`: exposes the AI assistant endpoints (Spring AI).
- `binance-client-starter`: shared starter with HMAC-signed WebClient.
- `observability`: Prometheus, Tempo, and Grafana configuration.
- `eureka-service`: service registry for discovery.

## Class Diagram
```mermaid
classDiagram
    class ApiGateway
    class OrderService
    class AccountBalanceService
    class MarketDataService
    class AiAssistantService
    class BinanceClientStarter
    class EurekaService
    class QueryAccountBalancesUseCase

    ApiGateway --> OrderService : routes
    ApiGateway --> AccountBalanceService : routes
    ApiGateway --> MarketDataService : routes
    AiAssistantService --> OrderService : delegates
    AccountBalanceService ..|> QueryAccountBalancesUseCase
    OrderService --> BinanceClientStarter : uses
    AccountBalanceService --> BinanceClientStarter : uses
    MarketDataService --> BinanceClientStarter : uses
    OrderService --> EurekaService : discovers
    AccountBalanceService --> EurekaService : discovers
    MarketDataService --> EurekaService : discovers
```

## Use Case Diagram
```mermaid
graph LR
    Trader((Trader)) ---|Places orders| UCPlace[Place/Test Orders]
    Trader ---|Checks status| UCStatus[Check Order Status]
    Trader ---|Cancels orders| UCCancel[Cancel Orders]
    Trader ---|Reviews balances| UCBalance[View Account Balances]
    Trader ---|Gets market data| UCMarket[Consume Market Data]
    Trader ---|Talks to assistant| UCAI[Interact with AI Assistant]

    UCPlace --> API[API Gateway]
    UCStatus --> API
    UCCancel --> API
    UCBalance --> API
    UCMarket --> API
    UCAI --> AIAssistant[AI Assistant Service]

    API --> OrderSvc[Order Service]
    API --> AccountSvc[Account Service]
    API --> MarketSvc[Market Data Service]
    AIAssistant --> OrderSvc
    OrderSvc & AccountSvc & MarketSvc --> BinanceTestnet[(Binance Spot Testnet)]
```

## Prerequisites
- Java 21
- Maven 3.9+
- Docker and Docker Compose

## Configure Secrets
1. Copy the sample file and customize it:
   ```bash
   cp .env.example .env.local
   ```
2. Fill `.env.local` with your keys:
   ```text
   BINANCE_API_KEY=<your_testnet_api_key>
   BINANCE_API_SECRET=<your_testnet_api_secret>
   OPENAI_API_KEY=<your_openai_api_key>
   ```
3. Commit `.env.example`, but **never** commit files with real secrets.

## First Run (build + compose)
1. Empaqueta los módulos para calentar `target/` y la caché local:
   ```bash
   mvn -T 1C -DskipTests clean package
   ```
2. Construye las imágenes Docker (BuildKit + caché Maven dentro del contenedor):
   ```bash
   ./scripts/build-images.sh
   ```
3. Levanta el stack (usa `.env.local` por defecto):
   ```bash
   ./scripts/start-stack.sh
   # o con otra env
   ./scripts/start-stack.sh --env-file prod.env
   ```

### Ciclo diario / cambios de código
- Si tocas Java y querés refrescar las imágenes rápidamente:
  ```bash
  mvn -T 1C -DskipTests package   # opcional: sólo cuando el código cambió
  ./scripts/build-images.sh       # recompila en paralelo usando BuildKit
  ./scripts/start-stack.sh        # recrea contenedores con las nuevas imágenes
  ```
- `build-images.sh` ejecuta `docker compose build --parallel` con `DOCKER_BUILDKIT=1`, reutilizando el caché de Maven (`RUN --mount=type=cache` en los Dockerfiles) y evitando descargar dependencias en cada build.

The script runs `docker compose --env-file <file> up -d` and starts:
- MongoDB (`localhost:27017`)
- Eureka (`http://localhost:8761`)
- API Gateway (`http://localhost:8085`)
- Order / Account / Market Data services (ports 8082/8083/8081)
- AI Assistant (`http://localhost:8084`)
- Observability: Prometheus (9090), Tempo (3200), Grafana (3000)

To stop everything:
```bash
docker compose down
```

## Swagger & Documentation
Aggregated Swagger via API Gateway:
- UI: `http://localhost:8085/swagger-ui.html`
- Available specs from the selector:
  - `API Gateway`
  - `Account Service`
  - `Order Service`
  - `Market Data Service`
  - `AI Assistant Service`

Each spec is also exposed under `http://localhost:8085/docs/<service>`, for example `http://localhost:8085/docs/order-service`.

## Typical Flows (via API Gateway)

### 1. Test an order
```bash
curl -X POST http://localhost:8085/orders/test \
  -H 'Content-Type: application/json' \
  -d '{
        "symbol": "BTCUSDT",
        "side": "BUY",
        "type": "MARKET",
        "quantity": "0.001"
      }'
```
- `order-service` generates a unique `clientOrderId`, sends it to Binance, and returns the ID in the response.
- Switch `/orders/test` to `/orders` to place a live order on Testnet.

### 2. Check order status
```bash
curl -G http://localhost:8085/orders \
  --data-urlencode 'symbol=BTCUSDT' \
  --data-urlencode 'origClientOrderId=<clientOrderId>'
```

### 3. Cancel an order
```bash
curl -X DELETE http://localhost:8085/orders \
  -H 'Content-Type: application/json' \
  -d '{
        "symbol": "BTCUSDT",
        "origClientOrderId": "<clientOrderId>"
      }'
```

### 4. Retrieve balances
```bash
curl http://localhost:8085/accounts/balances
```
- Returns cached balances; if Binance is reachable it refreshes and persists a Mongo snapshot.

## Example with the AI Assistant
The assistant listens directly on `http://localhost:8084/ai/commands` (it bypasses the gateway).

```bash
curl -X POST http://localhost:8084/ai/commands \
  -H 'Content-Type: application/json' \
  -d '{
        "message": "Place a limit buy order of 0.001 BTCUSDT at 60000"
      }'
```
- The assistant translates the message into a structured command and dispatches it via `order-service`.
- The `clientOrderId` generated by `order-service` is included in the assistant response (`payload.response`).

## Observability
- **Prometheus**: `http://localhost:9090`
- **Grafana**: `http://localhost:3000` (default credentials `admin/admin`)
- **Tempo**: `http://localhost:3200` for traces (visualized from Grafana)

## Run Services Individually
1. Start MongoDB and Eureka (via Docker or local installs).
2. Export the same secrets into your shell (`BINANCE_API_KEY`, `BINANCE_API_SECRET`, `OPENAI_API_KEY`).
3. Launch each microservice:
   ```bash
   mvn -pl <module> spring-boot:run \
     -Dspring-boot.run.jvmArguments="\
       -DSERVER_PORT=<port> \
       -DSpring.data.mongodb.uri=mongodb://localhost:27017/crypto \
       -DEUREKA_SERVER_URL=http://localhost:8761/eureka/"
   ```
   Replace `<module>` and `<port>` accordingly. For the AI assistant add `-DOPENAI_API_KEY=...`.

## References
- [Binance Spot Testnet](https://testnet.binance.vision/)
- [Springdoc OpenAPI](https://springdoc.org/)
- [Spring AI](https://docs.spring.io/spring-ai/)
