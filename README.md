# Invoice Platform — Cloud-Native Microservices Reference Project

A small but production-shaped **invoicing platform** built to demonstrate a real microservices architecture: event-driven services on Spring Boot, Kafka for async communication, a React/TypeScript UI, and a full path to Kubernetes on AWS (EKS, MSK, RDS) via Terraform and Helm.

This is a portfolio/reference project — the business domain (invoices, payments, notifications) is intentionally simple so the *architecture* is what stands out.

## Why this stack

| Concern | Choice | Why |
|---|---|---|
| Services | Java 21 + Spring Boot 3 | Industry-standard for enterprise microservices; strong Kafka/K8s ecosystem |
| Messaging | Apache Kafka | Decouples services, enables event sourcing / audit trail of invoice lifecycle |
| Data | PostgreSQL, **one database per service** | No shared DB — each service owns its data (proper microservices boundary) |
| Gateway | Spring Cloud Gateway | Single entry point, routing, cross-cutting concerns (rate limiting, auth) |
| Frontend | React + TypeScript + Vite | Fast dev loop, typed API contracts |
| Containers | Docker (multi-stage builds) | Reproducible builds, small runtime images |
| Orchestration | Kubernetes (EKS) via Helm | Declarative deploys, self-healing, autoscaling |
| IaC | Terraform | Reproducible AWS infrastructure, code-reviewed infra changes |
| CI/CD | GitHub Actions | Build/test on PR, build & push images, deploy via Helm |

## Architecture

```mermaid
flowchart LR
    subgraph Client
        UI[React SPA]
    end

    UI -->|HTTPS| GW[API Gateway<br/>Spring Cloud Gateway]

    GW --> INV[Invoice Service]
    GW --> PAY[Payment Service]
    GW --> NOT[Notification Service]

    INV -->|InvoiceCreated<br/>InvoiceStatusChanged| KAFKA[(Kafka)]
    PAY -->|PaymentReceived| KAFKA
    KAFKA -->|InvoiceCreated| PAY
    KAFKA -->|PaymentReceived| INV
    KAFKA -->|all events| NOT

    INV --> PGI[(Postgres<br/>invoices_db)]
    PAY --> PGP[(Postgres<br/>payments_db)]
    NOT --> PGN[(Postgres<br/>notifications_db)]

    subgraph AWS[AWS - EKS Cluster]
        GW
        INV
        PAY
        NOT
        KAFKA
    end
```

### Event flow (why Kafka, not just REST)

1. `invoice-service` creates an invoice → publishes `InvoiceCreated` to topic `invoices.events`.
2. `payment-service` consumes `InvoiceCreated` (keeps a local read-model), later records a payment → publishes `PaymentReceived` to topic `payments.events`.
3. `invoice-service` consumes `PaymentReceived` → updates invoice status (`DRAFT → SENT → PAID`) without a synchronous call to payment-service.
4. `notification-service` consumes everything on both topics → simulates sending an email/notification and stores an auditable log.

This means invoice-service and payment-service never call each other synchronously — they stay independently deployable and one being down doesn't break the other.

## Repository layout

```
invoice-platform/
├── services/
│   ├── invoice-service/       # Spring Boot – owns invoice lifecycle
│   ├── payment-service/       # Spring Boot – owns payments
│   ├── notification-service/  # Spring Boot – Kafka consumer, notification log
│   └── api-gateway/           # Spring Cloud Gateway
├── frontend/                  # React + TypeScript (Vite)
├── infra/
│   ├── k8s/helm/               # Helm umbrella chart + per-service subcharts
│   └── terraform/              # AWS: VPC, EKS, RDS, MSK, ECR
├── .github/workflows/         # CI (build/test) + CD (build image, deploy)
├── docker-compose.yml         # One-command local environment
└── docs/                      # Architecture notes, ADRs
```

## Running locally

```bash
docker compose up --build
```

This starts Postgres (x3), Kafka + Zookeeper, all four backend services, and the frontend.

- Frontend: http://localhost:5173
- API Gateway: http://localhost:8080
- Invoice service Swagger UI: http://localhost:8081/swagger-ui.html
- Payment service Swagger UI: http://localhost:8082/swagger-ui.html

## Path to production (AWS)

This repo ships the full infrastructure-as-code path, kept separate from the app code so it can be applied when/if you want a live demo:

1. `infra/terraform` — provisions VPC, EKS, RDS (per service), MSK (managed Kafka), ECR repositories.
2. `.github/workflows/cd.yml` — builds Docker images on merge to `main`, pushes to ECR.
3. `infra/k8s/helm` — Helm chart deploys the built images to EKS.

See `docs/deployment.md` for the exact `terraform apply` / `helm upgrade --install` sequence and estimated AWS cost.

## Status / roadmap

- [x] Domain services (invoice, payment, notification) with Kafka event flow
- [x] API Gateway + React frontend
- [x] Docker Compose local environment
- [x] Kubernetes/Helm chart (deployable to any cluster, incl. local kind/minikube)
- [x] Terraform for AWS (EKS/RDS/MSK/ECR)
- [x] CI pipeline (build + test)
- [ ] CD pipeline wired to a real AWS account (left as a manual step — avoids leaving live infra running)
- [ ] Observability stack (Prometheus/Grafana/OpenTelemetry) — see `docs/roadmap.md`

## License

MIT — use this freely as a reference or a base for your own projects.
