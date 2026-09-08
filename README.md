# FinCore — Digital Banking Microservices Platform

![Java](https://img.shields.io/badge/Java-21-007396)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-6DB33F)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2025.1.2-6DB33F)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791)
![Docker](https://img.shields.io/badge/Docker%20Compose-3%20profiles-2496ED)
![Status](https://img.shields.io/badge/status-active%20development-yellow)

FinCore is an evolving digital banking platform that demonstrates how core banking
capabilities — customers, accounts, cards, loans and money movement — can be decomposed into
independently deployable microservices while keeping security, reliability, traceability and
operability first-class concerns.

It is a learning and portfolio system, not a production banking system. Nothing here has been
through security review, load testing or regulatory hardening, and this README is explicit
about what is implemented versus what is planned.

---

## Table of Contents

- [Why This Project Exists](#why-this-project-exists)
- [Architecture](#architecture)
- [Microservices](#microservices)
- [Technology Stack](#technology-stack)
- [Implemented Features](#implemented-features)
- [Distributed-System Concepts](#distributed-system-concepts)
- [Security](#security)
- [Data & Persistence](#data--persistence)
- [Caching](#caching)
- [Messaging](#messaging)
- [Resilience & Fault Tolerance](#resilience--fault-tolerance)
- [Observability](#observability)
- [Infrastructure](#infrastructure)
- [Enhancements Beyond the Base Implementation](#enhancements-beyond-the-base-implementation)
- [Branch Strategy](#branch-strategy)
- [Project Structure](#project-structure)
- [Running the Project](#running-the-project)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [Roadmap](#roadmap)
- [Known Gaps](#known-gaps)
- [What This Project Demonstrates](#what-this-project-demonstrates)

---

## Why This Project Exists

The foundation of this repository was built while following the **EazyBytes Spring Boot
Microservices** course: three CRUD services behind a gateway, with Config Server, Eureka,
Resilience4j, Keycloak, Kafka/RabbitMQ streaming and a Grafana observability stack.

That base is deliberately generic. FinCore is the ongoing work of turning it into something
that behaves like a bank: real account lifecycles, balance movement with idempotency
guarantees, per-account transaction limits, verified beneficiaries, card issuance with PIN
security, and a loan origination flow.

The `main` branch preserves the course-based implementation. `feature/fincore-enhancements` is
where the domain modelling, new services and API redesign happen independently.

---

## Architecture

Clients enter through a single Spring Cloud Gateway. The gateway validates the JWT, maps realm
roles to Spring Security authorities, applies per-route resilience policies and load-balances
to service instances resolved from Eureka. Each business service owns its own PostgreSQL
database and never reaches into another service's schema — cross-service reads go over HTTP
through OpenFeign.

```mermaid
flowchart TB
    Client["Client / Postman"]

    subgraph Edge["Edge"]
        GW["API Gateway :8072<br/>Spring Cloud Gateway (WebFlux)<br/>JWT validation · RBAC · CircuitBreaker<br/>Retry · RedisRateLimiter · Correlation-ID"]
    end

    subgraph Platform["Platform Services"]
        CFG["Config Server :8071"]
        EUR["Eureka Server :8070"]
        KC["Keycloak :7080"]
    end

    subgraph Business["Business Microservices"]
        ACC["Accounts :8080<br/>customers · accounts<br/>beneficiaries · limits"]
        TXN["Transaction :8081<br/>transfers · deposits<br/>withdrawals"]
        LNS["Loans :8090<br/>loan applications"]
        CRD["Cards :9000<br/>issuance · PIN · lifecycle"]
        MSG["Message :9010<br/>email / sms functions"]
    end

    subgraph Data["Data Stores"]
        PG[("PostgreSQL<br/>accounts_db · transaction_db<br/>loans_db · cards_db")]
        RDS[("Redis<br/>rate-limiter state")]
        BRK[["Kafka / RabbitMQ"]]
    end

    subgraph Obs["Observability"]
        PROM["Prometheus"]
        TMP["Tempo"]
        LOKI["Loki + Alloy"]
        GRAF["Grafana"]
    end

    Client --> GW
    GW -->|JWKS| KC
    GW --> RDS
    GW --> ACC & LNS & CRD

    TXN -->|OpenFeign| ACC
    LNS -->|OpenFeign| ACC
    CRD -->|OpenFeign| ACC

    ACC & TXN & LNS & CRD --> PG
    MSG --- BRK

    ACC & TXN & LNS & CRD & GW -.register.-> EUR
    GW -.config.-> CFG

    ACC & LNS & CRD & GW -.metrics.-> PROM
    ACC & LNS & CRD & GW -.traces.-> TMP
    ACC & LNS & CRD & GW -.logs.-> LOKI
    PROM & TMP & LOKI --> GRAF
```

**Request flow — an internal transfer**

```text
POST /api/transactions/transfers   (Idempotency-Key header)
  └─ Transaction service
       ├─ replay check on idempotency_key             → return prior result if already seen
       ├─ Feign → Accounts  GET  /api/accounts/{no}            (status, balance, currency)
       ├─ Feign → Accounts  GET  /api/beneficiaries/{id}       (must be VERIFIED)
       ├─ Feign → Accounts  GET  /api/accounts/{no}/limits     (per-txn + daily caps)
       ├─ aggregate today's COMPLETED transfers and enforce the daily cap
       ├─ persist  INITIATED → PROCESSING
       ├─ Feign → Accounts  POST /api/internal/accounts/{id}/debit
       ├─ Feign → Accounts  POST /api/internal/accounts/{id}/credit
       └─ COMPLETED   (or FAILED, with the failure reason persisted)
```

---

## Microservices

| Service | Port | Responsibility | Database | Communication |
|---|---|---|---|---|
| **configserver** | 8071 | Centralised configuration — Spring Cloud Config, Git backend, profile-aware | — | HTTP (config pull) |
| **eurekaserver** | 8070 | Service registry and discovery | — | HTTP (registration / heartbeat) |
| **gatewayserver** | 8072 | Single entry point: routing, JWT auth, RBAC, circuit breaking, retry, rate limiting, correlation IDs | — | HTTP; `lb://` via Eureka; Redis for rate-limit state |
| **accounts** | 8080 | Customers, accounts, beneficiaries, transaction limits, internal debit/credit operations | `accounts_db` | REST (exposed); Eureka client |
| **transaction** | 8081 | Transfers, deposits, withdrawals, transaction history, idempotency | `transaction_db` | REST (exposed); OpenFeign → Accounts |
| **loans** | 8090 | Loan applications, credit-score lookup, application lifecycle | `loans_db` | REST (exposed); OpenFeign → Accounts |
| **cards** | 9000 | Card issuance, activation, status lifecycle, PIN set/change | `cards_db` | REST (exposed); OpenFeign → Accounts |
| **message** | 9010 | Email / SMS notification functions | — | Spring Cloud Stream (Kafka binder) |

Each service is a standalone Maven project with its own `pom.xml` and Maven wrapper — there is
no aggregator POM, so services build, version and deploy independently.

---

## Technology Stack

| Area | Technology |
|---|---|
| Language / Runtime | Java 21 |
| Framework | Spring Boot 4.1.0 (`transaction`: 4.1.1), Spring MVC, Spring WebFlux (gateway) |
| Microservices | Spring Cloud 2025.1.2 — Config Server, Netflix Eureka, Gateway (WebFlux server), OpenFeign, Spring Cloud Stream |
| Persistence | Spring Data JPA, Hibernate, PostgreSQL 16 |
| Caching / rate-limit store | Redis (reactive, gateway) |
| Messaging | Apache Kafka (prod compose) / RabbitMQ (default + qa compose) via Spring Cloud Stream |
| Security | Spring Security, OAuth2 Resource Server, JWT (Nimbus JOSE), Keycloak, BCrypt (`spring-security-crypto`) |
| Resilience | Resilience4j — CircuitBreaker, TimeLimiter, Retry; Gateway RequestRateLimiter |
| Observability | Spring Boot Actuator, Micrometer, Prometheus, Grafana, Tempo, Loki, Grafana Alloy, OpenTelemetry Java agent |
| Build / packaging | Maven, Maven Wrapper, Jib (daemonless image builds) |
| API docs | springdoc-openapi / Swagger UI — accounts, cards, loans |
| Infrastructure | Docker, Docker Compose (default / qa / prod), MinIO (Loki object store), NGINX (Loki gateway) |
| Utilities | Lombok, Jakarta Bean Validation, Spring Boot DevTools |

---

## Implemented Features

### Customer & Account Management (`accounts`)

- Customer CRUD with a `PENDING → ACTIVE → BLOCKED → CLOSED` status model
- Account creation with generated `FIN`-prefixed account numbers; one account per type per customer
- Account types `SAVINGS` / `CURRENT`; statuses `PENDING → ACTIVE → FROZEN → CLOSED`
- Guarded status transitions (`InvalidStatusTransitionException`) — a `CLOSED` account cannot change state
- Balance model with `currentBalance` and `reservedAmount`, currency held per account
- Composite `GET /api/accounts/{accountNumber}/details` returning account + customer, consumed by cards and loans
- Internal-only debit/credit endpoints (`/api/internal/accounts/{id}/debit|credit`) used by the transaction service
- JPA auditing on every entity: `createdAt`, `createdBy`, `updatedAt`, `updatedBy`
- Declared indexes on account number and customer id

### Beneficiaries (`accounts`)

- Add a beneficiary to an account, duplicate-guarded
- List beneficiaries per account; fetch a single beneficiary
- Beneficiary lifecycle `PENDING → VERIFIED → BLOCKED → REMOVED`; transfers require `VERIFIED`

### Transaction Limits (`accounts`)

- Default per-account-type limits externalised through `@ConfigurationProperties`
  (`FinCoreTransactionLimits`): per-transaction, daily transfer, daily withdrawal, daily deposit
- Defaults materialised into a per-account `TransactionLimit` row at account creation
- Read and override limits per account (`GET` / `PUT /api/accounts/{no}/limits`)

### Money Movement (`transaction`)

- **Transfers** — source validation, balance check, beneficiary verification, same-account guard,
  currency match, per-transaction and daily-cap enforcement, debit-then-credit
- **Deposits** and **withdrawals**, each with their own cap enforcement
- **Idempotency** — mandatory `Idempotency-Key` header on a unique-constrained column; replays
  return the original result instead of re-executing
- Transaction lifecycle `INITIATED → PROCESSING → COMPLETED | FAILED`, with a persisted failure reason
- Human-readable references (`TXN-YYYYMMDD-XXXXXXXX`)
- Paginated transaction history spanning both source and destination sides of an account
- Daily usage aggregated with a JPQL `SUM` scoped by type, status and day boundary
- Global exception handler mapping domain exceptions (insufficient balance, limit exceeded,
  account not active, processing failure) to structured error responses

### Cards (`cards`)

- Issuance validated against live account and customer status via Feign
- **Luhn-valid card numbers** generated from a database sequence with a computed check digit
- One card per type per account; five-year expiry set at issuance
- Lifecycle `PENDING → ACTIVE → BLOCKED → TEMPORARILY_FROZEN → EXPIRED` with transition guards
- **BCrypt-hashed PINs** — set and change PIN with verification on change; PINs are never stored in plaintext
- Per-card controls: daily limit, ATM / online / international toggles
- Lookup by card number and by customer

### Loans (`loans`) — in progress

- Loan application submission validated against account and customer status via Feign
- Sequence-based application numbers (`LNAPP<year><sequence>`)
- Application entity capturing loan type, requested amount, tenure, monthly income, employment
  type, purpose and credit score
- Credit-score lookup behind an `ICreditScoreService` seam (currently a fixed stub value)
- Application retrieval by application number and by customer
- Domain model in place for `Loan`, `LoanInstallment` and `LoanRepayment` — entities and
  repositories exist; approval, disbursement and repayment services are not yet written

### Platform

- Centralised configuration with `default` / `qa` / `prod` profiles
- Service discovery with client-side load balancing (`lb://ACCOUNTS`)
- Gateway path rewriting (`/fincore/{service}/**` → service root) and response-header enrichment
- Correlation-ID generation and propagation through the gateway filter chain

---

## Distributed-System Concepts

| Concept | Where it lives |
|---|---|
| Microservices architecture | Eight independently buildable Spring Boot services |
| Database-per-service | `accounts_db`, `transaction_db`, `loans_db`, `cards_db` — no cross-schema access |
| Service discovery | Eureka server + clients; gateway routes resolved via `lb://` |
| API Gateway | Spring Cloud Gateway (WebFlux) as the single ingress |
| Centralised configuration | Spring Cloud Config Server, Git backend, profile-aware |
| Synchronous service-to-service calls | OpenFeign clients from transaction, cards and loans → accounts |
| Asynchronous messaging | Spring Cloud Stream functions over a Kafka binder (`message`) |
| Idempotency | `Idempotency-Key` header + unique DB constraint in the transaction service |
| Transaction management | `@Transactional` service boundaries; explicit status writes on failure |
| Circuit breaking | Resilience4j on the accounts route with a fallback URI |
| Retry with backoff | Exponential-backoff retry on idempotent (`GET`) loans traffic |
| Time limiting | 4-second `TimeLimiter` on the gateway's default circuit-breaker config |
| Rate limiting | Redis token-bucket `RequestRateLimiter`, keyed per user, on the cards route |
| Distributed tracing | OpenTelemetry Java agent → Tempo; trace/span IDs in the log pattern |
| Correlation IDs | Gateway global filters generating and echoing `fincore-correlation-id` |
| Health checks | Actuator liveness/readiness probes driving Compose `depends_on` conditions |
| Externalised configuration | Environment-variable overrides layered over config-server values |
| Containerisation | Jib-built images across three Compose environments |

---

## Security

Implemented today:

- **Spring Security (reactive)** on the gateway — `@EnableWebFluxSecurity`, all non-`GET`
  traffic authenticated
- **OAuth2 Resource Server** validating JWTs against a Keycloak JWKS endpoint
  (`/realms/{realm}/protocol/openid-connect/certs`)
- **Role-based authorisation** — a custom `KeycloakRoleConverter` reads `realm_access.roles`
  from the token and maps them to `ROLE_`-prefixed authorities, enforced per route:

  | Route | Required role |
  |---|---|
  | `/fincore/accounts/**` | `ROLE_ACCOUNTS` |
  | `/fincore/cards/**` | `ROLE_CARDS` |
  | `/fincore/loans/**` | `ROLE_LOANS` |

- **BCrypt PIN hashing** in the cards service — PINs are hashed on set and verified via
  `matches()` on change
- **Keycloak** runs as a container in all three Compose environments as the identity provider

Not implemented — see [Known Gaps](#known-gaps): downstream services do not independently
verify JWTs, so they must stay on the internal network; there is no token relay or
service-to-service mTLS.

---

## Data & Persistence

- **PostgreSQL 16**, one logical database per business service
- **Spring Data JPA / Hibernate** with `ddl-auto: update` — schema is derived from entities;
  no migration tool is wired in yet
- **JPA auditing** via a shared `BaseEntity` (`@MappedSuperclass` + `AuditingEntityListener`)
  and an `AuditorAware` implementation per service
- Explicit **indexes** on hot lookup columns — account number, customer id, transaction
  reference, source/destination account, created-at
- **Unique constraints** enforcing business invariants — account number, transaction reference,
  idempotency key, card number
- **Database sequences** backing card numbers and loan application numbers
- Monetary amounts stored as `Long` minor units; currency as a 3-character code

---

## Caching

Redis is wired into the gateway as a reactive data source and backs the Spring Cloud Gateway
`RedisRateLimiter` (token bucket, keyed on a `user` request header with an `anonymous`
fallback). Redis is **not** currently used as an application-level read cache in the business
services — that is on the roadmap, not in the code.

---

## Messaging

- The `message` service is a Spring Cloud Stream application exposing `email` and `sms`
  functions composed as `email|sms`, bound to the `send-communication` (in) and
  `communication-sent` (out) destinations.
- The binder in source configuration is **Kafka**. The `prod` Compose environment ships an
  Apache Kafka 4.1 broker in KRaft mode; `default` and `qa` ship RabbitMQ.
- On `main`, the accounts service published account-created events through `StreamBridge` and
  consumed the acknowledgement to flip a communication flag. That publisher was removed during
  the accounts rewrite, so on the enhancement branch **the event pipeline is currently not
  wired end-to-end** — the consumer side exists while the producer side is being redesigned
  around the new domain model.

---

## Resilience & Fault Tolerance

Configured at the gateway with Resilience4j:

| Policy | Applied to | Configuration |
|---|---|---|
| Circuit breaker | `/fincore/accounts/**` | Sliding window 10, 50% failure threshold, 2 half-open calls, 10s open state; fallback → `/contactSupport` |
| Time limiter | Default (all circuit-broken routes) | 4-second timeout |
| Retry | `/fincore/loans/**`, `GET` only | 3 attempts, exponential backoff 100 ms → 1 s, multiplier 2 |
| Rate limiter | `/fincore/cards/**` | Redis token bucket — 1 replenish / 1 burst / 1 token per request |
| HTTP client timeouts | All routes | 1s connect, 10s response |

Retry is scoped to `GET` deliberately: replaying non-idempotent banking writes is precisely the
failure mode the transaction service's idempotency keys exist to prevent.

---

## Observability

The Compose stack provisions a full Grafana LGTM setup:

- **Spring Boot Actuator** on accounts, cards, loans, gateway, Eureka and Config Server, with
  liveness/readiness probes enabled and endpoints exposed in the Compose environments
- **Micrometer + Prometheus registry** (gateway, Config Server); Prometheus scrapes
  `/actuator/prometheus` every 5 s across all six platform and business targets
- **OpenTelemetry Java agent** attached via `JAVA_TOOL_OPTIONS`, exporting OTLP traces to
  **Tempo** on `:4318`
- **Loki** in a read/write/backend topology behind an NGINX gateway with **MinIO** object
  storage, fed by **Grafana Alloy** scraping container logs
- **Grafana** with Prometheus, Tempo and Loki datasources pre-provisioned, including a Loki
  derived field that extracts the trace ID from a log line and links straight into Tempo
- Log patterns carry `%X{trace_id}` and `%X{span_id}` so logs, traces and metrics correlate

---

## Infrastructure

Three Docker Compose environments under `docker-compose/`, sharing common fragments via
`extends`:

| Environment | Broker | Notes |
|---|---|---|
| `default/` | RabbitMQ 4.0 | Local development stack |
| `qa/` | RabbitMQ 4.0 | QA-profile configuration |
| `prod/` | Apache Kafka 4.1 (KRaft) | Prod-profile configuration |

Each brings up PostgreSQL 16, Keycloak 26, the full observability stack, and the platform and
business services in dependency order gated on health checks. Configuration is layered in
`common-config.yml`: `network-deploy-service` → `microservice-base-config` (memory limits, OTel
agent) → `microservice-configserver-config` (profile + config import) →
`microservice-eureka-config` (registry, datasource, actuator).

Container images are produced with **Jib** (`mvn compile jib:dockerBuild`) — no Dockerfiles and
no Docker daemon needed at build time.

---

## Enhancements Beyond the Base Implementation

### Base implementation — `main`

The `main` branch is the microservices foundation built while following the EazyBytes course:
accounts, cards and loans as thin CRUD services over a shared DTO shape, plus the platform
services (Config Server, Eureka, Gateway with Keycloak and Resilience4j), a Spring Cloud Stream
message service, and the Docker Compose + Grafana observability stack.

### Independent enhancements — `feature/fincore-enhancements`

The enhancement branch replaces the CRUD scaffolding with a modelled banking domain and adds an
entirely new service. The table below tracks that work.

| Enhancement | Description | Status |
|---|---|---|
| **Transaction microservice** | New service, absent from `main`: transfers, deposits, withdrawals, paginated history, full transaction state machine | 🟢 Completed |
| **Idempotent money movement** | Mandatory `Idempotency-Key`, unique-constrained, replay-safe across all three money-movement operations | 🟢 Completed |
| **Accounts domain rewrite** | Enum-driven account/customer status models, guarded transitions, balance + reserved-amount fields, per-currency accounts, generated account numbers, indexed schema | 🟢 Completed |
| **Customer management** | Full customer lifecycle API — create, read, list, update, status change, customer→accounts lookup | 🟢 Completed |
| **Beneficiary management** | Beneficiary entity, add/list/fetch, verification lifecycle, duplicate guards; transfers gated on `VERIFIED` | 🟢 Completed |
| **Transaction limits** | Externalised per-account-type defaults, per-account overrides, per-transaction and daily caps enforced at transfer/deposit/withdrawal time | 🟢 Completed |
| **Internal ledger API** | Dedicated `/api/internal/accounts/**` debit/credit surface consumed only by the transaction service | 🟢 Completed |
| **Cards domain rewrite** | Issuance against live account state, Luhn-valid sequence-based card numbers, BCrypt PIN set/change, lifecycle transitions, per-card channel controls | 🟢 Completed |
| **Service-to-service composition** | Feign clients from transaction, cards and loans into accounts, including a composite account+customer details endpoint | 🟢 Completed |
| **Domain exception model** | Typed exceptions (insufficient balance, limit exceeded, invalid transition, account not active) mapped by global handlers | 🟢 Completed |
| **Loans origination** | Loan application submission, sequence-based application numbers, credit-score seam, application queries | 🟡 In Progress |
| **Loan lifecycle** | `Loan`, `LoanInstallment`, `LoanRepayment` entities and repositories exist; approval, disbursement, EMI schedule generation and repayment services not yet implemented | 🟡 In Progress |
| **Eligibility engine** | `ILoansEligibilityService` seam created; scoring rules not yet implemented | 🔴 Planned |
| **Event pipeline rewire** | Reconnect Spring Cloud Stream publishing to the rewritten accounts/transaction domain | 🔴 Planned |
| **Transaction service platform parity** | Add Actuator, springdoc, Jib and a Compose entry so it joins the containerised stack | 🔴 Planned |

Legend: 🟢 Completed · 🟡 In Progress · 🔴 Planned

---

## Branch Strategy

```text
main
  ↓  Base microservices implementation (EazyBytes course foundation)
  ↓  accounts / cards / loans CRUD · gateway · config · discovery · streaming · observability
  ↓
feature/fincore-enhancements
  ↓  Independent banking domain modelling and architecture improvements
  ↓  transaction service · customers · beneficiaries · limits · card security · loan origination
```

`main` is kept as the reference base so the delta stays auditable.
`feature/fincore-enhancements` is where active development happens and is the branch to review
for current work.

---

## Project Structure

```text
fin-core/backend/
├── configserver/                 # Spring Cloud Config Server                :8071
├── eurekaserver/                 # Netflix Eureka service registry           :8070
├── gatewayserver/                # Spring Cloud Gateway (WebFlux)            :8072
│   └── src/main/java/com/fincore/gatewayserver/
│       ├── config/               # SecurityConfiguration, KeycloakRoleConverter
│       ├── controller/           # FallbackController
│       └── filter/               # Request/Response trace filters, correlation IDs
├── accounts/                     # Customers, accounts, beneficiaries, limits :8080
│   └── src/main/java/com/fincore/accounts/
│       ├── audit/  constants/  controller/  dto/  entity/
│       ├── exception/  mapper/  repository/  service/
├── transaction/                  # Transfers, deposits, withdrawals           :8081
├── loans/                        # Loan applications and lifecycle            :8090
├── cards/                        # Card issuance, PIN, lifecycle              :9000
├── message/                      # Spring Cloud Stream email/sms functions    :9010
├── docker-compose/
│   ├── default/                  # Local stack (RabbitMQ)
│   ├── qa/                       # QA stack (RabbitMQ)
│   ├── prod/                     # Prod stack (Kafka)
│   └── observability/            # Prometheus, Tempo, Loki, Alloy, Grafana configs
└── README.md
```

---

## Running the Project

### Prerequisites

| Requirement | Version |
|---|---|
| JDK | 21 |
| Maven | 3.9+ (or the bundled `mvnw` / `mvnw.cmd` in each service) |
| Docker + Docker Compose | recent |
| PostgreSQL | 16 (or use the Compose container) |
| Redis | required by the gateway rate limiter — see note below |
| Kafka or RabbitMQ | only needed for the `message` service |

### Configuration and secrets

Service `application.yaml` files currently carry local development defaults inline. **Do not
reuse them outside local development** — override every credential with environment variables
before running anywhere shared:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://<host>:5432/<db>
export SPRING_DATASOURCE_USERNAME=<user>
export SPRING_DATASOURCE_PASSWORD=<password>
export EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://<host>:8070/eureka/
export SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_JWK_SET_URI=http://<keycloak>/realms/<realm>/protocol/openid-connect/certs
export SPRING_DATA_REDIS_HOST=<host>
export SPRING_CLOUD_STREAM_KAFKA_BINDER_BROKERS=<host>:9092
```

Moving the committed values out of the YAML files is tracked under [Known Gaps](#known-gaps).

### Option A — Docker Compose (full stack)

```bash
# 1. Build a container image for each service (run from every service directory)
mvn compile jib:dockerBuild

# 2. The Postgres data volume is declared external — create it once
docker volume create fincore-postgres-data

# 3. Bring up the stack
cd docker-compose/default      # or qa/ or prod/
docker compose up -d

# 4. Watch services come up healthy
docker compose ps
```

Compose starts services in dependency order — Config Server → Eureka → Postgres/broker →
accounts, loans, cards → gateway — each gated on the previous service's readiness probe.

> Image tags in the Compose files (`:s12`, `:s13`) may lag the tag configured in the Jib plugin.
> Align them before starting, or rebuild with the tag Compose expects.

### Option B — Running locally from source

Start in this order:

```bash
cd eurekaserver  && mvn spring-boot:run    # :8070
cd configserver  && mvn spring-boot:run    # :8071
cd accounts      && mvn spring-boot:run    # :8080
cd transaction   && mvn spring-boot:run    # :8081
cd loans         && mvn spring-boot:run    # :8090
cd cards         && mvn spring-boot:run    # :9000
cd gatewayserver && mvn spring-boot:run    # :8072
cd message       && mvn spring-boot:run    # :9010 (requires a broker)
```

Create the four databases before starting the business services:

```sql
CREATE DATABASE accounts_db;
CREATE DATABASE transaction_db;
CREATE DATABASE loans_db;
CREATE DATABASE cards_db;
```

Hibernate creates the tables on first start (`ddl-auto: update`).

The gateway needs **Redis on `localhost:6379`** and **Keycloak reachable at the configured JWKS
URI**. Neither is started by the local-run path, and Redis has no Compose entry yet, so run it
yourself:

```bash
docker run -d -p 6379:6379 redis:7
```

### Verifying the stack

| Check | URL |
|---|---|
| Eureka dashboard (registered instances) | http://localhost:8070 |
| Config Server — accounts config | http://localhost:8071/accounts/default |
| Gateway routes | http://localhost:8072/actuator/gateway/routes |
| Service health | `http://localhost:{port}/actuator/health` |
| Readiness probe | `http://localhost:{port}/actuator/health/readiness` |
| Prometheus targets | http://localhost:9090/targets |
| Grafana | http://localhost:3000 |
| Keycloak | http://localhost:7080 |
| RabbitMQ management (default / qa) | http://localhost:15672 |

### Calling the API through the gateway

External traffic goes through `http://localhost:8072/fincore/{service}/...`, which the gateway
rewrites to the service root. Non-`GET` calls need a Keycloak-issued bearer token carrying the
matching realm role.

```bash
curl -X POST http://localhost:8072/fincore/accounts/api/accounts \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"customerId":1,"accountType":"SAVINGS","currency":"INR"}'
```

The transaction service does not have a gateway route yet — call it directly on `:8081` during
development:

```bash
curl -X POST http://localhost:8081/api/transactions/transfers \
  -H "Idempotency-Key: $(uuidgen)" \
  -H "Content-Type: application/json" \
  -d '{"sourceAccountNumber":"FIN...","beneficiaryId":1,"amount":50000,"description":"rent"}'
```

---

## API Documentation

`springdoc-openapi` is on the classpath for **accounts**, **cards** and **loans**. With a
service running:

| Service | Swagger UI | OpenAPI JSON |
|---|---|---|
| accounts | http://localhost:8080/swagger-ui.html | http://localhost:8080/v3/api-docs |
| cards | http://localhost:9000/swagger-ui.html | http://localhost:9000/v3/api-docs |
| loans | http://localhost:8090/swagger-ui.html | http://localhost:8090/v3/api-docs |

The accounts service carries a top-level `@OpenAPIDefinition` and annotated operations on the
customer API. The transaction service does not have springdoc wired in yet.

### Selected endpoints

**Accounts** (`:8080`)

```text
POST   /api/customers                               GET   /api/customers
GET    /api/customers/{customerId}                  PUT   /api/customers/{customerId}
PATCH  /api/customers/{customerId}/status           GET   /api/customers/{customerId}/accounts
POST   /api/accounts                                GET   /api/accounts/{accountNumber}
PATCH  /api/accounts/{accountNumber}/status         GET   /api/accounts/{accountNumber}/details
POST   /api/accounts/{accountNumber}/beneficiaries  GET   /api/accounts/{accountNumber}/beneficiaries
GET    /api/beneficiaries/{beneficiaryId}           PATCH /api/beneficiaries/{beneficiaryId}/status
GET    /api/accounts/{accountNumber}/limits         PUT   /api/accounts/{accountNumber}/limits
POST   /api/internal/accounts/{accountId}/debit     POST  /api/internal/accounts/{accountId}/credit
GET    /api/internal/accounts/{accountId}
```

**Transaction** (`:8081`)

```text
POST   /api/transactions/transfers          (Idempotency-Key required)
POST   /api/transactions/deposits           (Idempotency-Key required)
POST   /api/transactions/withdrawals        (Idempotency-Key required)
GET    /api/transactions/{transactionReference}
GET    /api/transactions?accountNumber=...&page=&size=
```

**Cards** (`:9000`)

```text
POST   /api/cards/issue                     POST  /api/cards/{cardNumber}/activate
GET    /api/cards/{cardNumber}/details      GET   /api/cards/customer/{customerId}
PUT    /api/cards/{cardNumber}/status       POST  /api/cards/set-pin
PUT    /api/cards/update-pin
```

**Loans** (`:8090`)

```text
POST   /api/loans/applications
GET    /api/loans/applications/{applicationNumber}
GET    /api/loans/applications/customer/{customerId}
```

---

## Testing

Stated plainly: each service currently carries only the Spring Boot generated `contextLoads()`
smoke test. There is no unit, integration or contract suite yet, and no coverage figure is
claimed.

Test dependencies already on the classpath and ready to build on: JUnit 5 with
`spring-boot-starter-test` (JUnit, Mockito, AssertJ), the sliced `spring-boot-starter-*-test`
starters (Web MVC, Data JPA, Validation, Actuator), `spring-cloud-stream-test-binder` for the
message service, and `reactor-test` for the gateway.

Building out this suite is the top roadmap item.

---

## Roadmap

Everything in this section is **planned, not implemented**.

**Testing & quality**
- Unit tests for service-layer business rules — limits, status transitions, idempotency replay
- Integration tests with Testcontainers for PostgreSQL, Kafka and Redis
- Web-layer slice tests, and Feign client contract tests with WireMock

**Domain**
- Loan eligibility engine using credit score, income, employment type and existing exposure
- Loan approval, disbursement, EMI schedule generation and repayment processing
- Real credit-score integration replacing the stub
- Transaction approval workflows for high-value transfers
- Scheduled/standing instructions and external (inter-bank) transfers
- Fraud detection service — velocity checks and anomaly rules over the transaction stream
- Dedicated audit service consuming domain events into an immutable audit log
- Statement generation and export

**Platform**
- Rewire the event pipeline to publish account and transaction domain events via Spring Cloud Stream
- Bring the transaction service to platform parity — Actuator, springdoc, Jib, Compose, gateway route
- Redis read-through caching for account and limit lookups (cache-aside)
- Flyway or Liquibase migrations to replace `ddl-auto: update`
- Move secrets to environment variables or a secrets manager, and purge them from committed YAML
- Token relay so downstream services validate JWTs independently
- Distributed locking or optimistic concurrency on balance updates
- Saga / transactional-outbox pattern for cross-service consistency on transfers

**Infrastructure & delivery**
- CI/CD pipeline — build, test, image publish
- Kubernetes manifests / Helm charts
- Cloud deployment
- Grafana dashboards and alert rules committed alongside the datasource provisioning

---

## Known Gaps

Stated openly rather than glossed over — several are the roadmap's starting points.

- **Test coverage** — only generated smoke tests exist today.
- **Secrets in source control** — database passwords, the Config Server encrypt key and IdP
  bootstrap credentials are inline in committed YAML and Compose files. They are local
  development values, but they need to move to environment variables.
- **Schema management** — `ddl-auto: update` is convenient for iteration and unsuitable beyond
  it; no migration tool is wired in.
- **Config Server is not consumed by the business services on the enhancement branch** — the
  `spring.config.import` lines are commented out during the domain rewrite, so services read
  their local `application.yaml` and register with Eureka directly. The Config Server itself
  still points at the upstream course config repository.
- **Event pipeline is disconnected** — the `message` service consumer exists, but the
  accounts-side publisher was removed during the rewrite.
- **Transaction service is not fully onboarded** — no Actuator, springdoc, Jib config, Compose
  entry or gateway route yet.
- **Balance updates have no concurrency control** — concurrent debits against the same account
  are not guarded by optimistic locking.
- **Cross-service transfers are not atomic** — a failure between debit and credit marks the
  transaction `FAILED` but does not compensate the debit; the planned saga/outbox work addresses
  this.
- **Downstream services are unauthenticated** — JWT validation happens only at the gateway.
- **Prometheus registry coverage is uneven** — the scrape config targets all six services, but
  the `micrometer-registry-prometheus` dependency currently sits only on the gateway and Config
  Server.
- **Redis has no Compose entry** despite the gateway depending on it.

---

## What This Project Demonstrates

For a Java Backend / Spring Boot / Microservices role, this repository shows hands-on work in:

- **Microservices design** — decomposing a banking domain into services with clear ownership
  boundaries and a database-per-service model
- **Spring Boot 4 / Spring Cloud 2025** — a current-generation stack across eight services
- **REST API design** — resource-oriented endpoints, DTO/entity separation using Java records,
  Bean Validation, structured error responses through global exception handlers
- **Service-to-service communication** — declarative OpenFeign clients over Eureka-resolved,
  load-balanced service IDs, including composite endpoints designed around consumer needs
- **Data modelling with JPA/Hibernate** — auditing, indexing, unique constraints, database
  sequences, JPQL aggregation queries, pagination
- **Distributed-systems correctness** — idempotency keys for safe retries, explicit transaction
  state machines, limit enforcement across service boundaries
- **Resilience engineering** — circuit breakers with fallbacks, time limiters, backoff retry
  scoped deliberately to idempotent methods, Redis-backed rate limiting
- **API gateway patterns** — path rewriting, per-route filters, correlation-ID propagation,
  centralised authentication
- **Security** — OAuth2 resource server, JWT validation against an external IdP, custom claim →
  authority mapping, role-based route authorisation, BCrypt credential hashing
- **Observability** — Actuator, Micrometer/Prometheus metrics, OpenTelemetry tracing into Tempo,
  structured logs into Loki, trace-to-log correlation in Grafana
- **Containerisation and environments** — Jib image builds and multi-environment Docker Compose
  with health-gated startup ordering
- **Engineering judgement** — reading an existing codebase, rewriting it toward a real domain
  model, and being precise about what is finished versus what is still in progress

---

<sub>The base implementation on <code>main</code> was built while following the EazyBytes Spring
Boot Microservices course. The banking domain model, the transaction service and the
architecture work on <code>feature/fincore-enhancements</code> are developed independently.</sub>
