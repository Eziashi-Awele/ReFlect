# Default VPC subnets required for the RDS subnet group (RDS requires >= 2 AZs)
data "aws_subnets" "default" {
  filter {
    name   = "vpc-id"
    values = [data.aws_vpc.default.id]
  }
}

resource "aws_db_subnet_group" "default" {
  name       = "${var.project_name}-db-subnet-${var.environment}"
  subnet_ids = data.aws_subnets.default.ids

  tags = {
    Name = "${var.project_name}-db-subnet-${var.environment}"
  }
}

# ------------------------------------------------------------------------------
# Amazon RDS PostgreSQL (Free Tier: Single-AZ, db.t3.micro, 20 GB, private)
# ------------------------------------------------------------------------------
resource "aws_db_instance" "postgres" {
  identifier             = "${var.project_name}-db-${var.environment}"
  engine                 = "postgres"
  engine_version         = "16"
  instance_class         = "db.t3.micro"
  allocated_storage      = 20
  storage_type           = "gp2"
  multi_az               = false
  publicly_accessible    = false
  db_name                = var.db_name
  username               = var.db_username
  password               = var.db_password
  db_subnet_group_name   = aws_db_subnet_group.default.name
  vpc_security_group_ids = [aws_security_group.db.id]

  # Fast creation and clean teardown after Friday's demo
  backup_retention_period = 0
  skip_final_snapshot     = true
  deletion_protection     = false
}
