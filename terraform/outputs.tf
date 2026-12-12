output "project_id" {
  description = "MongoDB Atlas Project ID"
  value       = mongodbatlas_project.franchises.id
}

output "cluster_name" {
  description = "Provisioned cluster name"
  value       = mongodbatlas_advanced_cluster.franchises.name
}

output "connection_srv" {
  description = "MongoDB Atlas SRV connection string"
  value       = mongodbatlas_advanced_cluster.franchises.connection_strings[0].standard_srv
  sensitive   = true
}