variable "mongodbatlas_public_key" {
  description = "MongoDB Atlas API Public Key"
  type        = string
  sensitive   = true
}

variable "mongodbatlas_private_key" {
  description = "MongoDB Atlas API Private Key"
  type        = string
  sensitive   = true
}

variable "org_id" {
  description = "MongoDB Atlas Organization ID"
  type        = string
}

variable "project_name" {
  description = "MongoDB Atlas Project Name"
  type        = string
  default     = "franchises-api"
}

variable "cluster_name" {
  description = "MongoDB Atlas Cluster Name"
  type        = string
  default     = "franchises-cluster"
}

variable "db_username" {
  description = "Database user for the application"
  type        = string
  default     = "franchises_app"
}

variable "db_password" {
  description = "Database password for the application user"
  type        = string
  sensitive   = true
}

variable "allowed_cidr_block" {
  description = "CIDR block allowed to connect to Atlas (restrict in production)"
  type        = string
  default     = "0.0.0.0/0"
}