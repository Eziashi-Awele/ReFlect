# Use the account's default VPC (the fastest option for a 2-day deadline)
data "aws_vpc" "default" {
  default = true
}

# Firewall for the app server: HTTP (80) and HTTPS (443) only; no SSH port 22 needed (we use SSM)
resource "aws_security_group" "web" {
  name_prefix = "${var.project_name}-web-${var.environment}-"
  description = "Allow HTTP and HTTPS to the app server"
  vpc_id      = data.aws_vpc.default.id

  ingress {
    description = "HTTP from anywhere"
    from_port   = 80
    to_port     = 80
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  ingress {
    description = "HTTPS from anywhere"
    from_port   = 443
    to_port     = 443
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  dynamic "ingress" {
    for_each = var.ssh_cidr != null ? [var.ssh_cidr] : []
    content {
      description = "Optional restricted SSH fallback"
      from_port   = 22
      to_port     = 22
      protocol    = "tcp"
      cidr_blocks = [ingress.value]
    }
  }

  egress {
    description = "All outbound traffic"
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  lifecycle {
    create_before_destroy = true
  }
}

# Firewall for the database: only the app server may connect, on the Postgres port
resource "aws_security_group" "db" {
  name        = "${var.project_name}-db-${var.environment}"
  description = "Allow PostgreSQL only from the app server"
  vpc_id      = data.aws_vpc.default.id

  ingress {
    description     = "PostgreSQL from the web security group"
    from_port       = 5432
    to_port         = 5432
    protocol        = "tcp"
    security_groups = [aws_security_group.web.id]
  }
}
