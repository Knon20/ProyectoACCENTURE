terraform {
  required_version = ">= 1.5.0"

  required_providers {
    mongodbatlas = {
      source  = "mongodb/mongodbatlas"
      version = "~> 1.24"
    }
  }
}

provider "mongodbatlas" {
  public_key  = var.mongodbatlas_public_key
  private_key = var.mongodbatlas_private_key
}

resource "mongodbatlas_project" "franchises" {
  name   = var.project_name
  org_id = var.org_id
}

resource "mongodbatlas_advanced_cluster" "franchises" {
  project_id   = mongodbatlas_project.franchises.id
  name         = var.cluster_name
  cluster_type = "REPLICASET"

  replication_specs {
    region_configs {
      provider_name         = "TENANT"
      backing_provider_name = "AWS"
      region_name           = "US_EAST_1"
      priority              = 7

      electable_specs {
        instance_size = "M0"
      }
    }
  }
}

resource "mongodbatlas_database_user" "app_user" {
  username           = var.db_username
  password           = var.db_password
  project_id         = mongodbatlas_project.franchises.id
  auth_database_name = "admin"

  roles {
    role_name     = "readWrite"
    database_name = "franchises_db"
  }
}

resource "mongodbatlas_project_ip_access_list" "allowed_access" {
  project_id = mongodbatlas_project.franchises.id
  cidr_block = var.allowed_cidr_block
  comment    = "Access rule managed by Terraform"
}