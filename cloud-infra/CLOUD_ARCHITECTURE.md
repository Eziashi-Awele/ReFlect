# Cloud Architecture & DevOps Plan — Student Accountability Management System (Group #18)

**Course:** CPE434 — Software Engineering I (Covenant University)  
**Target Platform:** Amazon Web Services (AWS)  
**Backend Stack:** Java 25 / Spring Boot 4.2.0 (Maven) + PostgreSQL  
**Target Demo:** Friday, December 4, 2026  

---

## 1. System Mapping (UML → AWS Services)

Based on `Group #18 uml.pdf` and the Scrum Team Charter, the application has five core cloud requirements:

| Application Need | UML Entities / Features | AWS Service (Production) | Local Dev Equivalent |
| :--- | :--- | :--- | :--- |
| **Frontend Web App** | Student dashboard, goals, tasks, matching, chat, admin panel | **Amazon S3 + CloudFront** (or **AWS Amplify**) | Local dev server / Nginx container |
| **Backend API & Auth** | `User`, `Goal`, `Task`, `MatchingService`, `Report`, `ReportReview` | **Amazon EC2 (Docker + Nginx HTTPS)** or **ECS Fargate + ALB** | Local Docker container |
| **Real-Time Chat** | `Conversation`, `Message` (`TEXT`, `IMAGE`, `FILE`) | **EC2 / ALB with WebSocket support** (or REST polling fallback) | Local backend WebSocket/REST |
| **Relational Database** | 15+ linked entities & enums (`UserRole`, `AccountStatus`, etc.) | **Amazon RDS for PostgreSQL** (`db.t4g.micro` / `db.t3.micro` Free Tier) | **PostgreSQL 16** (Docker) |
| **Media & File Storage** | `User.profilePicture`, `CompletionProof.fileUrl`, `Message` attachments | **Amazon S3** (private/presigned URLs + CORS) | **LocalStack S3** (Docker) |
| **Container Registry & CI/CD** | GitHub PR reviews & automated checks | **Amazon ECR + GitHub Actions** | Docker + `terraform validate` |

---

## 2. S3 Object Storage Layout

All user-uploaded files must go to **S3** (never local container disk, which resets on every redeploy):

- `s3://sams-group18-media-<env>/`
  - `profile-pictures/{userId}/{filename}` → `User.profilePicture`
  - `completion-proofs/{taskCompletionId}/{filename}` → `CompletionProof.fileUrl`
  - `chat-attachments/{conversationId}/{messageId}/{filename}` → `Message` (`IMAGE` / `FILE`)

**Best practice:** Backend generates **S3 Pre-signed URLs** (or streams via AWS SDK using an EC2/ECS IAM Role—no hardcoded AWS keys in code).

---

## 3. Team Integration Contract (Share with Frontend & Backend)

To ensure smooth deployment next week, Backend and Frontend should follow these 5 rules:

1. **No hardcoded `localhost` URLs:** Frontend reads `API_BASE_URL` / `WS_URL` from environment variables.
2. **All config via `.env`:** Use the shared `.env.example` (`PORT`, `DATABASE_URL`, `JWT_SECRET`, `S3_BUCKET`, `AWS_REGION`, `CORS_ORIGIN`).
3. **Healthcheck endpoint:** Backend must expose `GET /health` returning HTTP `200 OK` (used by Docker/ALB/load balancers).
4. **No local file writes for uploads:** Use S3 SDK (`@aws-sdk/client-s3` or `boto3`) pointing to `S3_ENDPOINT` locally (LocalStack) and real AWS S3 in production.
5. **Database migrations in code:** Schema changes must run via migration scripts (`prisma migrate`, `alembic`, `manage.py migrate`, or SQL files), not manual GUI edits.

---

## 4. Cloud Engineer Timeline (Dec 1 – Dec 4)

- **Dec 1–2 (Repo & Local Stack):**
  - Initialize GitHub repo structure, `.gitignore`, `.gitattributes`, and CI (`ci.yml`).
  - Spin up local Postgres 16 + LocalStack S3 with Docker (`local/docker-compose.yml`).
  - Provision base S3 bucket, ECR repo, IAM role, and security groups in Terraform.
- **Dec 3 (Infra & App Integration):**
  - Align `.env.example` and database configuration with Spring Boot (`Java 25` / `Maven`).
  - Finalize compute (`ec2.tf`) and database wiring (`rds.tf` or managed Postgres).
  - Containerize Spring Boot with a multi-stage `Dockerfile`.
- **Dec 4 (Demo Day):**
  - Deploy live environment to AWS, seed sample demo data, and verify end-to-end with QA & PO.
  - Run `terraform destroy` after grading to keep Free Tier usage clean.
