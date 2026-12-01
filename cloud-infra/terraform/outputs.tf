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
