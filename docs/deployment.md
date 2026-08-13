# Deployment guide

There are three ways to run this project, in increasing order of how much it
resembles a real production deployment.

## 1. Local, single command

```bash
docker compose up --build
```

Everything — Postgres x3, Kafka+Zookeeper, all four backend services, the
frontend — runs on your machine. No cloud account needed. This is the fastest
way to see the whole event flow (create invoice → record payment → notification
fires) end to end.

## 2. Local Kubernetes (kind / minikube)

Useful for exercising the Helm chart without any cloud cost.

```bash
kind create cluster --name invoice-platform

# Build and load images
for svc in invoice-service payment-service notification-service api-gateway; do
  docker build -t $svc:dev services/$svc
  kind load docker-image $svc:dev --name invoice-platform
done
docker build -t frontend:dev frontend --build-arg VITE_API_BASE_URL=http://invoice-platform.local
kind load docker-image frontend:dev --name invoice-platform

# Postgres + Kafka for local k8s: reuse docker-compose's containers, or install
# Strimzi (https://strimzi.io/quickstarts/) for something closer to prod.

helm upgrade --install invoice-platform infra/k8s/helm/invoice-platform \
  -f infra/k8s/helm/invoice-platform/values.yaml \
  -f infra/k8s/helm/invoice-platform/values-dev.yaml
```

## 3. AWS (EKS + RDS + MSK)

This is the "real" path, provisioned entirely by Terraform. See
`infra/terraform/README.md` for the full sequence
(`terraform init/plan/apply`) and `infra/k8s/README.md` for how the Helm
chart consumes the RDS/MSK endpoints Terraform outputs.

The GitHub Actions workflow `cd.yml` automates build → push to ECR → `helm
upgrade` but is `workflow_dispatch`-only (manual trigger) on purpose — a real
AWS deployment costs money for as long as it's running, so it shouldn't fire
on every push to `main` for a portfolio project. Run `terraform destroy` when
you're done demoing.
