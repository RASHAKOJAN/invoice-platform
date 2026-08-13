variable "aws_region" {
  description = "AWS region to deploy into"
  type        = string
  default     = "eu-central-1"
}

variable "project_name" {
  description = "Short name used to prefix/tag all resources"
  type        = string
  default     = "invoice-platform"
}

variable "environment" {
  description = "Deployment environment (dev/staging/prod) — used in resource names and tags"
  type        = string
  default     = "prod"
}

variable "vpc_cidr" {
  description = "CIDR block for the VPC"
  type        = string
  default     = "10.42.0.0/16"
}

variable "eks_cluster_version" {
  description = "Kubernetes version for the EKS control plane"
  type        = string
  default     = "1.30"
}

variable "eks_node_instance_types" {
  description = "EC2 instance types for the EKS managed node group"
  type        = list(string)
  default     = ["t3.medium"]
}

variable "eks_node_desired_size" {
  type    = number
  default = 2
}

variable "eks_node_min_size" {
  type    = number
  default = 1
}

variable "eks_node_max_size" {
  type    = number
  default = 4
}

variable "rds_instance_class" {
  description = "Instance class for each per-service RDS Postgres instance"
  type        = string
  default     = "db.t4g.micro"
}

variable "rds_allocated_storage_gb" {
  type    = number
  default = 20
}

variable "db_services" {
  description = "One RDS Postgres instance is created per entry (mirrors the database-per-service pattern used by the app)"
  type        = list(string)
  default     = ["invoices", "payments", "notifications"]
}

variable "db_master_password" {
  description = "Master password for the RDS instances. Pass via TF_VAR_db_master_password or a secrets manager — never commit a real value."
  type        = string
  sensitive   = true
}

variable "msk_kafka_version" {
  type    = string
  default = "3.7.x"
}

variable "msk_broker_instance_type" {
  type    = string
  default = "kafka.t3.small"
}

variable "msk_broker_count" {
  description = "Must be a multiple of the number of AZs used"
  type        = number
  default     = 2
}

variable "ecr_repository_names" {
  description = "One ECR repo per container image built by CI"
  type        = list(string)
  default     = ["invoice-service", "payment-service", "notification-service", "api-gateway", "frontend"]
}

variable "tags" {
  description = "Common tags applied to every resource"
  type        = map(string)
  default = {
    Project   = "invoice-platform"
    ManagedBy = "terraform"
  }
}
