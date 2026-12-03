variable "aws_region" {
  description = "AWS region for deployment"
  type        = string
  default     = "us-east-1"
}

variable "project_name" {
  description = "Short lowercase project identifier"
  type        = string
  default     = "sams-group18"
}

variable "environment" {
  description = "Deployment environment (dev, staging, prod)"
  type        = string
  default     = "staging"
}

variable "allowed_origins" {
  description = "Frontend origins allowed to upload/read via S3 presigned URLs"
  type        = list(string)
  default     = ["http://localhost:3000", "http://localhost:5173"]
}

variable "ssh_cidr" {
  description = "Optional CIDR (e.g. '1.2.3.4/32') allowed to SSH (port 22) if SSM is unavailable; null keeps port 22 closed"
  type        = string
  default     = null
}

variable "ssh_public_key" {
  description = "Optional SSH public key string if using the SSH fallback; null skips creating an EC2 key pair"
  type        = string
  default     = null
}

variable "db_name" {
  description = "Initial PostgreSQL database name on RDS"
  type        = string
  default     = "reflect"
}

variable "db_username" {
  description = "Master PostgreSQL username on RDS"
  type        = string
  default     = "reflect_admin"
}

variable "db_password" {
  description = "Master PostgreSQL password (set via TF_VAR_db_password or interactive prompt; never commit)"
  type        = string
  sensitive   = true
}
