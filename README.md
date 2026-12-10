# spring-payment-project

A sample payment microservice: create a payment, then capture or cancel it.

**It is a demo.** It moves no money, talks to no payment provider and takes no card or bank details. It has no authentication.

Built with Java 21, Spring Boot 4.2, Spring Data JPA (H2), Actuator, Gradle 9 and Karate 1.5.

## Run

You need JDK 21. The Gradle wrapper downloads everything else.

```sh
./gradlew bootRun
```

The service listens on <http://localhost:8080>. To build and run the jar instead:

```sh
./gradlew bootJar
java -jar build/libs/spring-payment-project-0.0.1-SNAPSHOT.jar --server.port=8080
```

## API

| Method | Path | Does | Success | Errors |
| --- | --- | --- | --- | --- |
| `POST` | `/api/payments` | Create a pending payment | 201, with `Location` | 400 |
| `GET` | `/api/payments` | List (`?status=PENDING`, `CAPTURED` or `CANCELLED` to filter) | 200 | 400 |
| `GET` | `/api/payments/{id}` | Read | 200 | 404 |
| `POST` | `/api/payments/{id}/capture` | Capture a pending payment | 200 | 404, 409 |
| `POST` | `/api/payments/{id}/cancel` | Cancel a pending payment | 200 | 404, 409 |

A request body:

```json
{ "amount": 49.99, "currency": "USD", "reference": "ORDER-100", "description": "Annual plan" }
```

`amount` is required, at least 0.01, with at most two decimal places. `currency` is a three-letter upper-case code. `reference` is required (100 characters at most). `description` is optional (500 at most).

A payment starts as `PENDING`. Only a pending payment can be captured or cancelled; anything else returns `409`.

Errors are returned as [problem details](https://www.rfc-editor.org/rfc/rfc9457). Validation errors list each field under `errors`.

```sh
curl -i -X POST http://localhost:8080/api/payments \
  -H 'Content-Type: application/json' -d '{"amount":49.99,"currency":"USD","reference":"ORDER-100"}'
curl http://localhost:8080/api/payments
curl -X POST http://localhost:8080/api/payments/1/capture
```

## Actuator

- `GET /actuator/health` (also `/liveness` and `/readiness`)
- `GET /actuator/info`

No other endpoints are exposed.

## Test

```sh
./gradlew build
```

This runs the JUnit tests and the Karate scenarios. For Karate, it starts the application on a free port.

To run Karate against an application that is already running:

```sh
./gradlew test --rerun-tasks -DbaseUrl=http://localhost:8080
```

- Scenarios: `src/test/resources/karate/`
- Report: `build/karate-reports/karate-summary.html`

## Data

H2 runs in memory, so payments are lost on restart. To keep them in a file:

```sh
PAYMENT_DB_URL=jdbc:h2:file:./data/payments ./gradlew bootRun
```
