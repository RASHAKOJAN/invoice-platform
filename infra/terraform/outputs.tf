output "eks_cluster_name" {
  value = module.eks.cluster_name
}

output "eks_cluster_endpoint" {
  value = module.eks.cluster_endpoint
}

output "configure_kubectl" {
  description = "Run this after apply to point kubectl/helm at the new cluster"
  value       = "aws eks update-kubeconfig --region ${var.aws_region} --name ${module.eks.cluster_name}"
}

output "ecr_repository_urls" {
  value = module.ecr.repository_urls
}

output "rds_endpoints" {
  description = "Map of service name -> RDS endpoint, for values-prod.yaml's dbHost fields"
  value       = { for svc, mod in module.rds : svc => mod.endpoint }
}

output "msk_bootstrap_brokers_tls" {
  description = "For externalConfig.kafkaBootstrapServers in values-prod.yaml"
  value       = module.msk.bootstrap_brokers_tls
}
