terraform {
  required_version = ">= 1.7.0"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.60"
    }
  }

  # State is shared and locked so more than one person (or CI) can safely run
  # `terraform apply`. Bootstrap this bucket/table once, by hand, before first use:
  #   aws s3api create-bucket --bucket invoice-platform-tfstate-<account-id> ...
  #   aws dynamodb create-table --table-name invoice-platform-tf-locks ...
  backend "s3" {
    bucket         = "CHANGE_ME-invoice-platform-tfstate"
    key            = "invoice-platform/terraform.tfstate"
    region         = "eu-central-1"
    dynamodb_table = "invoice-platform-tf-locks"
    encrypt        = true
  }
}
