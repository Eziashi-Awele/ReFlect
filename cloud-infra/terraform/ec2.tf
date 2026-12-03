# Latest official Ubuntu 24.04 LTS (Noble) AMI from Canonical
data "aws_ami" "ubuntu" {
  most_recent = true
  owners      = ["099720109477"] # Canonical

  filter {
    name   = "name"
    values = ["ubuntu/images/hvm-ssd-gp3/ubuntu-noble-24.04-amd64-server-*"]
  }

  filter {
    name   = "virtualization-type"
    values = ["hvm"]
  }
}

# Optional SSH key pair (only created if var.ssh_public_key is provided)
resource "aws_key_pair" "deployer" {
  count      = var.ssh_public_key != null ? 1 : 0
  key_name   = "${var.project_name}-deployer-${var.environment}"
  public_key = var.ssh_public_key
}

# ------------------------------------------------------------------------------
# Amazon EC2 App Server (Free Tier: t3.micro, 20 GB gp3, SSM + Docker + Swap)
# ------------------------------------------------------------------------------
resource "aws_instance" "app" {
  ami                         = data.aws_ami.ubuntu.id
  instance_type               = "t3.micro"
  iam_instance_profile        = aws_iam_instance_profile.backend_app.name
  vpc_security_group_ids      = [aws_security_group.web.id]
  associate_public_ip_address = true
  key_name                    = var.ssh_public_key != null ? aws_key_pair.deployer[0].key_name : null

  root_block_device {
    volume_size = 20
    volume_type = "gp3"
  }

  # Enforce IMDSv2 to protect IAM role credentials from SSRF
  metadata_options {
    http_tokens = "required"
  }

  user_data = <<-EOF
    #!/usr/bin/env bash
    set -euo pipefail

    # 1. Create 2 GB swap file so Java 25 Spring Boot doesn't OOM on 1 GB RAM
    if [ ! -f /swapfile ]; then
      fallocate -l 2G /swapfile
      chmod 600 /swapfile
      mkswap /swapfile
      swapon /swapfile
      echo '/swapfile none swap sw 0 0' >> /etc/fstab
    fi

    # 2. Install Docker, Compose v2, and Caddy (reverse proxy on 80/443 -> 8080)
    apt-get update -y
    apt-get install -y docker.io docker-compose-v2 caddy
    systemctl enable --now docker
    usermod -aG docker ubuntu || true

    # 3. Configure Caddy to forward port 80 -> Spring Boot on 8080
    cat << 'CADDY' > /etc/caddy/Caddyfile
    :80 {
        reverse_proxy localhost:8080
    }
    CADDY
    systemctl reload caddy || systemctl restart caddy

    # 4. Prepare app directory
    mkdir -p /opt/reflect
    chown -R ubuntu:ubuntu /opt/reflect
  EOF

  tags = {
    Name = "${var.project_name}-app-${var.environment}"
  }
}
