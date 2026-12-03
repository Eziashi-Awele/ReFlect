output "media_bucket_name" {
  description = "S3 bucket name for profile pictures, completion proofs, and chat attachments"
  value       = aws_s3_bucket.media.bucket
}

output "ecr_repository_url" {
  description = "ECR repository URL for pushing backend Docker images"
  value       = aws_ecr_repository.backend.repository_url
}

output "backend_iam_role_arn" {
  description = "IAM Role ARN for backend compute to access S3"
  value       = aws_iam_role.backend_app.arn
}

output "rds_endpoint" {
  description = "RDS PostgreSQL endpoint (host:port) for SPRING_DATASOURCE_URL"
  value       = aws_db_instance.postgres.endpoint
}

output "rds_db_name" {
  description = "RDS PostgreSQL database name"
  value       = aws_db_instance.postgres.db_name
}

output "ec2_instance_id" {
  description = "EC2 instance ID (for AWS SSM Session Manager)"
  value       = aws_instance.app.id
}

output "ec2_public_ip" {
  description = "Public IPv4 address of the EC2 app server"
  value       = aws_instance.app.public_ip
}

output "cloudfront_url" {
  description = "HTTPS URL via CloudFront (campus-firewall safe)"
  value       = "https://${aws_cloudfront_distribution.app.domain_name}"
}
