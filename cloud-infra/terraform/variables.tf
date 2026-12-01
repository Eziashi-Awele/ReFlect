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
