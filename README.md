# Spring Boot Actuator and Spring Boot Admin Server

Two separate Spring Boot projects:

| Folder | Role | Port |
|---|---|---|
| `OrderService/` | REST API for orders stored in MongoDB, with Actuator and the Admin client | 8081 |
| `admin-server/` | Spring Boot Admin dashboard that monitors OrderService | 8888 |

## Requirements
JDK 17 or newer (21 works), Maven (bundled with IntelliJ IDEA), MongoDB running on `localhost:27017`.

macOS (Homebrew):
```
brew tap mongodb/brew
brew install mongodb-community
brew services start mongodb-community
```

## Run (open each folder as its own IntelliJ project)
1. Run `AdminServerApplication` (port 8888).
2. Run `OrderServiceApplication` (port 8081).
3. Open http://localhost:8888 for the dashboard.

## Order API (`/api/orders`)
| Method | URL | Body |
|---|---|---|
| POST | `/api/orders` | `{"customerId":"103","product":"Macbook","amount":89.0}` |
| GET | `/api/orders/allorders` | |
| GET | `/api/orders/customer/{customerId}` | |
| PUT | `/api/orders/{id}` | same JSON as POST |
| DELETE | `/api/orders/{id}` | |

## Actuator endpoints (OrderService, http://localhost:8081/actuator)
`/actuator` (discovery), `/actuator/info`, `/actuator/health`, `/actuator/beans`,
`/actuator/metrics`, `/actuator/metrics/jvm.memory.used`, `/actuator/httpexchanges`

## Admin Server
`http://localhost:8888` shows each registered service: health, JVM memory, CPU, threads,
HTTP traces, beans, environment, loggers. The Admin Server also has its own actuator at
`http://localhost:8888/actuator/health`, `/actuator/metrics` and `/actuator/beans`.
