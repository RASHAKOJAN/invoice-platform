# Terraform — AWS infrastructure

Provisions everything the Helm chart (`infra/k8s/helm`) expects to find already
running: a VPC, an EKS cluster, one RDS Postgres instance per service, an MSK
(managed Kafka) cluster, and ECR repositories for the 5 container images.

```
infra/terraform/
├── main.tf              # wires the modules together
├── variables.tf
├── outputs.tf            # cluster name/endpoint, RDS endpoints, MSK brokers, ECR URLs
├── versions.tf            # provider + remote state backend (S3 + DynamoDB lock)
├── modules/
│   ├── rds/               # one Postgres instance per db_services entry
│   ├── msk/                # managed Kafka cluster
│   └── ecr/                # one repo per container image, with a lifecycle policy
└── environments/prod/
    └── terraform.tfvars.example
```

VPC and EKS use the community `terraform-aws-modules/vpc` and
`terraform-aws-modules/eks` modules rather than hand-rolled resources — that's
the standard, well-audited way to stand these up in a real codebase.

## Before you run this

1. **Bootstrap remote state** (one-time, by hand): create an S3 bucket and a
   DynamoDB table, then fill in their names in `versions.tf`'s `backend "s3"` block.
2. Set the DB master password out-of-band: `export TF_VAR_db_master_password="$(openssl rand -base64 24)"`.
3. Copy `environments/prod/terraform.tfvars.example` to `terraform.tfvars` and adjust.

## Running it

```bash
cd infra/terraform
terraform init
terraform plan  -var-file=environments/prod/terraform.tfvars
terraform apply -var-file=environments/prod/terraform.tfvars
```

Then point kubectl/helm at the new cluster and deploy the app:

```bash
$(terraform output -raw configure_kubectl)
helm upgrade --install invoice-platform ../k8s/helm/invoice-platform \
  -f ../k8s/helm/invoice-platform/values.yaml \
  -f ../k8s/helm/invoice-platform/values-prod.yaml \
  --set image.registry=$(terraform output -json ecr_repository_urls | jq -r '."invoice-service"' | cut -d/ -f1)
```

## Cost note

This is sized for a demo, not real production traffic: a single NAT gateway,
`t3.medium` EKS nodes, `db.t4g.micro` RDS instances, and 2 `kafka.t3.small` MSK
brokers. Ballpark **$150–250/month** while it's running. `terraform destroy`
tears it all down — there is no reason to leave this running when you're not
actively demoing it.

```bash
terraform destroy -var-file=environments/prod/terraform.tfvars
```
