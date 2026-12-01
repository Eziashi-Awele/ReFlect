#!/usr/bin/env bash
set -euo pipefail

BUCKET_NAME="${S3_BUCKET:-sams-group18-media-local}"

echo "Creating local S3 bucket: ${BUCKET_NAME}"
awslocal s3 mb "s3://${BUCKET_NAME}" || true

echo "Configuring CORS on ${BUCKET_NAME} for local frontend uploads"
awslocal s3api put-bucket-cors \
  --bucket "${BUCKET_NAME}" \
  --cors-configuration '{
    "CORSRules": [
      {
        "AllowedOrigins": ["http://localhost:3000", "http://localhost:5173"],
        "AllowedMethods": ["GET", "PUT", "POST", "HEAD"],
        "AllowedHeaders": ["*"],
        "ExposeHeaders": ["ETag"],
        "MaxAgeSeconds": 3000
      }
    ]
  }'

echo "LocalStack S3 initialization complete."
