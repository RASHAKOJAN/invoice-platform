variable "service_name" {
  description = "e.g. \"invoices\" -> creates database invoices_db, user invoices_user"
  type        = string
}

variable "project_name" {
  type = string
}

variable "environment" {
  type = string
}

variable "vpc_id" {
  type = string
}

variable "subnet_ids" {
  type = list(string)
}

variable "instance_class" {
  type = string
}

variable "allocated_storage" {
  type = number
}

variable "master_password" {
  type      = string
  sensitive = true
}

variable "allowed_cidr_block" {
  description = "CIDR allowed to reach Postgres on 5432 (the VPC CIDR — only in-cluster pods should ever reach this)"
  type        = string
}

resource "aws_db_subnet_group" "this" {
  name       = "${var.project_name}-${var.service_name}-${var.environment}"
  subnet_ids = var.subnet_ids
}

resource "aws_security_group" "this" {
  name_prefix = "${var.project_name}-${var.service_name}-rds-"
  vpc_id      = var.vpc_id

  ingress {
    description = "Postgres from inside the VPC only"
    from_port   = 5432
    to_port     = 5432
    protocol    = "tcp"
    cidr_blocks = [var.allowed_cidr_block]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  lifecycle {
    create_before_destroy = true
  }
}

resource "aws_db_instance" "this" {
  identifier     = "${var.project_name}-${var.service_name}-${var.environment}"
  engine         = "postgres"
  engine_version = "16"
  instance_class = var.instance_class

  allocated_storage     = var.allocated_storage
  max_allocated_storage = var.allocated_storage * 5 # allow storage autoscaling up to 5x
  storage_type          = "gp3"
  storage_encrypted     = true

  db_name  = "${var.service_name}_db"
  username = "${var.service_name}_user"
  password = var.master_password
  port     = 5432

  db_subnet_group_name   = aws_db_subnet_group.this.name
  vpc_security_group_ids = [aws_security_group.this.id]
  publicly_accessible    = false

  multi_az                = var.environment == "prod"
  backup_retention_period = var.environment == "prod" ? 7 : 1
  deletion_protection     = var.environment == "prod"
  skip_final_snapshot     = var.environment != "prod"

  apply_immediately = var.environment != "prod"
}

output "endpoint" {
  value = aws_db_instance.this.address
}

output "database_name" {
  value = aws_db_instance.this.db_name
}
