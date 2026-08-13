provider "aws" {
  region = var.aws_region

  default_tags {
    tags = merge(var.tags, { Environment = var.environment })
  }
}

data "aws_availability_zones" "available" {
  state = "available"
}

locals {
  azs             = slice(data.aws_availability_zones.available.names, 0, 3)
  name            = "${var.project_name}-${var.environment}"
  private_subnets = [for i, az in local.azs : cidrsubnet(var.vpc_cidr, 4, i)]
  public_subnets  = [for i, az in local.azs : cidrsubnet(var.vpc_cidr, 4, i + 8)]
}

# ---------------------------------------------------------------------------
# Networking — using the well-maintained community module rather than hand
# rolling VPC/subnet/route-table resources; this is the standard approach in
# production Terraform codebases.
# ---------------------------------------------------------------------------
module "vpc" {
  source  = "terraform-aws-modules/vpc/aws"
  version = "~> 5.8"

  name = "${local.name}-vpc"
  cidr = var.vpc_cidr

  azs             = local.azs
  private_subnets = local.private_subnets
  public_subnets  = local.public_subnets

  enable_nat_gateway   = true
  single_nat_gateway   = true # cost-optimized for a demo/portfolio deployment; use per-AZ NAT in real prod
  enable_dns_hostnames = true

  # Required so the AWS Load Balancer Controller and EKS can auto-discover subnets
  public_subnet_tags = {
    "kubernetes.io/role/elb"                     = "1"
    "kubernetes.io/cluster/${local.name}-eks"    = "shared"
  }
  private_subnet_tags = {
    "kubernetes.io/role/internal-elb"            = "1"
    "kubernetes.io/cluster/${local.name}-eks"    = "shared"
  }
}

# ---------------------------------------------------------------------------
# EKS
# ---------------------------------------------------------------------------
module "eks" {
  source  = "terraform-aws-modules/eks/aws"
  version = "~> 20.24"

  cluster_name    = "${local.name}-eks"
  cluster_version = var.eks_cluster_version

  vpc_id     = module.vpc.vpc_id
  subnet_ids = module.vpc.private_subnets

  cluster_endpoint_public_access = true

  eks_managed_node_groups = {
    default = {
      instance_types = var.eks_node_instance_types
      min_size       = var.eks_node_min_size
      max_size       = var.eks_node_max_size
      desired_size   = var.eks_node_desired_size
    }
  }

  # Lets pods assume IAM roles (IRSA) — needed by the AWS Load Balancer
  # Controller and by any service that talks to AWS APIs directly.
  enable_irsa = true
}

# ---------------------------------------------------------------------------
# ECR — one repository per container image
# ---------------------------------------------------------------------------
module "ecr" {
  source              = "./modules/ecr"
  repository_names    = var.ecr_repository_names
  project_name        = var.project_name
}

# ---------------------------------------------------------------------------
# RDS — one Postgres instance per service (database-per-service, all the way
# down to the infrastructure layer, not just logically inside a shared DB).
# ---------------------------------------------------------------------------
module "rds" {
  source   = "./modules/rds"
  for_each = toset(var.db_services)

  service_name       = each.value
  project_name       = var.project_name
  environment        = var.environment
  vpc_id             = module.vpc.vpc_id
  subnet_ids         = module.vpc.private_subnets
  instance_class     = var.rds_instance_class
  allocated_storage  = var.rds_allocated_storage_gb
  master_password    = var.db_master_password
  allowed_cidr_block = var.vpc_cidr
}

# ---------------------------------------------------------------------------
# MSK — managed Kafka, replacing the docker-compose Kafka+Zookeeper containers
# ---------------------------------------------------------------------------
module "msk" {
  source = "./modules/msk"

  project_name      = var.project_name
  environment       = var.environment
  vpc_id            = module.vpc.vpc_id
  subnet_ids        = module.vpc.private_subnets
  kafka_version     = var.msk_kafka_version
  broker_instance_type = var.msk_broker_instance_type
  broker_count      = var.msk_broker_count
  allowed_cidr_block = var.vpc_cidr
}
