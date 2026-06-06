# Reactive Stock Price Service

A non-blocking, reactive RESTful service built with **Spring WebFlux** and **Project Reactor** to provide real-time stock price data using Server-Sent Events (SSE).

## Technology Stack

- **Java 17**
- **Spring Boot** with **Spring WebFlux** (reactive, non-blocking)
- **Project Reactor** (`Mono` / `Flux`)
- **Docker** & **Docker Compose**
- **Spring Boot Actuator** (health checks)

## Prerequisites

- Docker >= 20.x and Docker Compose >= 1.29
- Java 17+ and Maven (only needed for local development)

## Project Structure

```
.
├── src/
│   └── main/
│       ├── java/com/example/stock_price_service_webflux/
│       │   ├── StockPriceServiceWebfluxApplication.java  # Entry point
│       │   ├── StockController.java                       # REST endpoints
│       │   ├── StockService.java                          # In-memory data source
│       │   ├── StockPrice.java                            # Immutable data record
│       │   └── ReactiveRequestLoggingFilter.java          # WebFilter for logging
│       └── resources/
│           └── application.properties
├── Dockerfile
├── docker-compose.yml
├── .env.example
└── pom.xml
```

## Environment Variables

Copy `.env.example` to `.env` before running:

```bash
cp .env.example .env
```

| Variable      | Default | Description                         |
|---------------|---------|-------------------------------------|
| `SERVER_PORT` | `8080`  | Port the application listens on     |

## Run with Docker Compose (Recommended)

```bash
# Build and start the service in detached mode
docker-compose up --build -d

# Check service health
docker-compose ps

# View logs
docker-compose logs -f app

# Stop the service
docker-compose down
```

The service will be available at `http://localhost:8080` once the health check passes.

## Run Locally (Development)

```bash
# Build
./mvnw clean package -DskipTests

# Run
./mvnw spring-boot:run
```

## API Endpoints

### Health Check
```
GET /actuator/health
```

### Single Stock Price
```
GET /api/stocks/{symbol}
```
**Example:**
```bash
curl http://localhost:8080/api/stocks/AAPL
```
**Response (200 OK):**
```json
{
  "symbol": "AAPL",
  "price": 150.0,
  "timestamp": 1717603200000
}
```
**Response (404 Not Found):** Returned when the symbol does not exist.

### Multiple Stock Prices
```
GET /api/stocks?symbols=SYMBOL1,SYMBOL2
```
**Example:**
```bash
curl "http://localhost:8080/api/stocks?symbols=AAPL,GOOG,MSFT"
```
**Response (200 OK):**
```json
[
  { "symbol": "AAPL", "price": 150.0, "timestamp": 1717603200000 },
  { "symbol": "GOOG", "price": 2800.0, "timestamp": 1717603200000 },
  { "symbol": "MSFT", "price": 300.0, "timestamp": 1717603200000 }
]
```
> Invalid or unknown symbols are silently ignored.

### Real-Time SSE Stream
```
GET /api/stocks/stream/{symbol}
```
Streams a new `StockPrice` event every **2 seconds** with the price fluctuating randomly within ±5% of the base price.

**Example:**
```bash
# Use -N to disable buffering and see events as they arrive
curl -N http://localhost:8080/api/stocks/stream/MSFT
```
**Response (text/event-stream):**
```
data:{"symbol":"MSFT","price":298.42,"timestamp":1717603200000}

data:{"symbol":"MSFT","price":305.17,"timestamp":1717603202001}
```

## Seeded Stock Data

| Symbol | Base Price |
|--------|-----------|
| AAPL   | $150.00   |
| GOOG   | $2800.00  |
| MSFT   | $300.00   |
| AMZN   | $3400.00  |
| TSLA   | $700.00   |

## Architecture Notes

- **No blocking calls** — all reactive pipelines use `Mono`/`Flux` operators exclusively. No `.block()`, `.blockFirst()`, or `.blockLast()` are used.
- **Thread safety** — price fluctuation uses `ThreadLocalRandom` instead of a shared `Random` instance to avoid contention.
- **WebFilter logging** — `ReactiveRequestLoggingFilter` non-blockingly logs the HTTP method, path, and duration (ms) for every `/api/**` request.
- **Separation of concerns** — controller (HTTP layer), service (business/data logic), and model (immutable record) are kept separate.
