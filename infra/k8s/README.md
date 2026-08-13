# Kubernetes deployment

`helm/invoice-platform` is a single umbrella chart. Every service is declared once,
under `services:` in `values.yaml`, and the templates in `templates/` range over
that map — so adding a 6th microservice later is a values.yaml entry, not five new
YAML files.

## What this chart does NOT manage

Postgres and Kafka are deliberately **not** part of this chart. Stateful data
infrastructure is provisioned separately:

- **Local (kind/minikube):** run `docker compose up postgres-invoices postgres-payments postgres-notifications kafka zookeeper` from the repo root, or install the [Strimzi Kafka operator](https://strimzi.io/quickstarts/) plus plain Postgres `Deployment`s if you want everything inside the cluster.
- **AWS (prod):** RDS (one instance per service) and MSK, both provisioned by `infra/terraform`. Endpoints are wired into the chart via `values-prod.yaml` (`dbHost`, `externalConfig.kafkaBootstrapServers`).

This mirrors how most real platform teams split things: the app team owns the
Helm chart for their services, the platform/infra team owns the data layer via
Terraform, and the two are connected by a handful of endpoint values — not a
shared codebase.

## Usage

```bash
# Local (after `kind load docker-image invoice-service:dev ...`)
helm upgrade --install invoice-platform ./helm/invoice-platform \
  -f ./helm/invoice-platform/values.yaml \
  -f ./helm/invoice-platform/values-dev.yaml

# Production (EKS) — normally run by .github/workflows/cd.yml, not by hand
helm upgrade --install invoice-platform ./helm/invoice-platform \
  -f ./helm/invoice-platform/values.yaml \
  -f ./helm/invoice-platform/values-prod.yaml \
  --set image.tag=$(git rev-parse --short HEAD)
```

## Why Helm over raw manifests / Kustomize

For a project this size either would work. Helm was chosen here specifically to
demonstrate templating with a values-driven, DRY structure (one `deployment.yaml`
template for 5 services, not 5 near-duplicate files) and the dev/prod values
overlay pattern, which is the most common way real orgs manage the same chart
across environments.
