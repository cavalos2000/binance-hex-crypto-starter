# Binance Hex Crypto Starter

Microservicios en Java 21 + Spring Boot 3 (WebFlux, MongoDB, Hexagonal) para operar contra **Binance Spot Testnet** y un asistente de IA sobre Spring AI.

## Módulos principales
- `api-gateway`: entrada única, realiza service discovery vía Eureka y expone Swagger agregado.
- `order-service`: envía órdenes firmadas a Binance (place/test/cancel/list).
- `account-service`: consulta balances y los cachea en Mongo.
- `marketdata-service`: REST + SSE hacia Binance (REST públicos y streams).
- `ai-assistant-service`: punto de entrada para el asistente (usa Spring AI).
- `binance-client-starter`: starter compartido con WebClient firmado HMAC.
- `observability`: configuración de Prometheus, Tempo y Grafana.
- `eureka-service`: servidor de registro para los microservicios.

---

## Requisitos
- Java 21
- Maven 3.9+
- Docker y Docker Compose

---

## Configuración de secretos
1. Copia el ejemplo y edítalo:
   ```bash
   cp .env.example .env.local
   ```
2. Completa en `.env.local`:
   ```text
   BINANCE_API_KEY=tu_api_key_de_testnet
   BINANCE_API_SECRET=tu_api_secret_de_testnet
   OPENAI_API_KEY=tu_api_key_de_openai
   ```
3. El `.env.example` puede versionarse; **no subas** el archivo con tus claves reales.

---

## Build del proyecto
```bash
mvn -T 1C -DskipTests clean package
```

---

## Levantar todo el stack con Docker
```bash
# Usa .env.local por defecto
./scripts/start-stack.sh

# O bien especifica otro archivo de entorno
./scripts/start-stack.sh --env-file prod.env
```

Esto ejecuta `docker compose --env-file <archivo> up -d` y levanta:
- MongoDB (`localhost:27017`)
- Eureka (`http://localhost:8761`)
- Gateway (`http://localhost:8085`)
- order/account/marketdata services (puertos 8082/8083/8081)
- AI assistant (8084)
- Observabilidad: Prometheus (9090), Tempo (3200), Grafana (3000)

Para detenerlos:
```bash
docker compose down
```

---

## Swagger & Documentación
Swagger agregado (vía API Gateway):
- UI: `http://localhost:8085/swagger-ui.html`
- Entradas disponibles en el selector:
  - `API Gateway` (propio)
  - `Account Service`
  - `Order Service`
  - `Market Data Service`
  - `AI Assistant Service`

Cada spec también está disponible en `http://localhost:8085/docs/<servicio>`, por ejemplo: `http://localhost:8085/docs/order-service`.

---

## Flujos típicos (mediante API Gateway)

### 1. Probar una orden (test order)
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
- El `order-service` genera internamente un `clientOrderId` único, lo envía a Binance y lo devuelve en la respuesta.
- Cambia `/orders/test` por `/orders` para enviar una orden real a Testnet.

### 2. Consultar el estado de una orden
```bash
curl -G http://localhost:8085/orders \
  --data-urlencode 'symbol=BTCUSDT' \
  --data-urlencode 'origClientOrderId=<el_clientOrderId_devuelto>'
```

### 3. Cancelar una orden
```bash
curl -X DELETE http://localhost:8085/orders \
  -H 'Content-Type: application/json' \
  -d '{
        "symbol": "BTCUSDT",
        "origClientOrderId": "<el_clientOrderId_devuelto>"
      }'
```

### 4. Obtener balances
```bash
curl http://localhost:8085/accounts/balances
```
- Devuelve los balances en cache; si Binance está disponible, refresca y almacena un snapshot en Mongo.

---

## Ejemplo con el asistente de IA
El asistente continúa escuchando en `http://localhost:8084/ai/commands` (no pasa por el gateway).

```bash
curl -X POST http://localhost:8084/ai/commands \
  -H 'Content-Type: application/json' \
  -d '{
        "message": "Coloca una orden límite de compra de 0.001 BTCUSDT a 60000"
      }'
```
- El servicio traduce el mensaje a un comando estructurado y envía la orden vía `order-service`.
- El `clientOrderId` generado por `order-service` se incluye en la respuesta del asistente (bajo `payload.response`).

---

## Observabilidad
- **Prometheus**: `http://localhost:9090`
- **Grafana**: `http://localhost:3000` (usuario/contraseña por defecto `admin/admin`)
- **Tempo**: expuesto en `http://localhost:3200` para trazas (se visualizan desde Grafana)

---

## Ejecutar servicios individualmente
1. Levanta MongoDB y Eureka (con Docker o instalados localmente).
2. Exporta los mismos secretos en tu entorno (`BINANCE_API_KEY`, `BINANCE_API_SECRET`, `OPENAI_API_KEY`).
3. Arranca cada microservicio:
   ```bash
   mvn -pl <modulo> spring-boot:run \
     -Dspring-boot.run.jvmArguments="\
       -DSERVER_PORT=<puerto> \
       -DSpring.data.mongodb.uri=mongodb://localhost:27017/crypto \
       -DEUREKA_SERVER_URL=http://localhost:8761/eureka/"
   ```
   Ajusta `<modulo>` y `<puerto>` según corresponda. Para el AI assistant añade `-DOPENAI_API_KEY=...`.

---

## Referencias
- [Binance Spot Testnet](https://testnet.binance.vision/)
- [Springdoc OpenAPI](https://springdoc.org/)
- [Spring AI](https://docs.spring.io/spring-ai/)
