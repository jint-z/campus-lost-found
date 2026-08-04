#!/usr/bin/env bash
# =============================================
# 校园失物招领系统 - 服务器一键部署脚本
# 用法：将项目上传到服务器后，在项目根目录执行
#   bash deploy/setup-server.sh
# =============================================
set -euo pipefail

cd "$(dirname "$0")/.."
echo "==> 项目目录: $(pwd)"

# ---------- 1. 安装 Docker ----------
if ! command -v docker >/dev/null 2>&1; then
  echo "==> 安装 Docker..."
  curl -fsSL https://get.docker.com | sh
  systemctl enable --now docker
fi
echo "==> Docker: $(docker --version)"

# ---------- 2. 安装 docker compose 插件 ----------
if ! docker compose version >/dev/null 2>&1; then
  echo "==> 安装 docker compose 插件..."
  mkdir -p /usr/local/lib/docker/cli-plugins
  curl -SL "https://github.com/docker/compose/releases/latest/download/docker-compose-linux-$(uname -m)" \
    -o /usr/local/lib/docker/cli-plugins/docker-compose
  chmod +x /usr/local/lib/docker/cli-plugins/docker-compose
fi
echo "==> Compose: $(docker compose version)"

# ---------- 3. 生成 .env（首次） ----------
if [ ! -f .env ]; then
  echo "==> 生成 .env（随机数据库密码与 JWT 密钥）..."
  {
    echo "MYSQL_ROOT_PASSWORD=$(openssl rand -hex 16)"
    echo "JWT_SECRET=$(openssl rand -hex 32)"
    echo "HTTP_PORT=80"
  } > .env
  chmod 600 .env
  echo "==> .env 已生成并设置权限 600，请妥善保管"
else
  echo "==> .env 已存在，跳过生成"
fi

# ---------- 4. 构建并启动 ----------
echo "==> 构建并启动容器（首次构建需要几分钟）..."
docker compose up -d --build

# ---------- 5. 健康检查 ----------
echo "==> 等待服务就绪..."
for i in $(seq 1 30); do
  if curl -sf http://localhost/api/items >/dev/null 2>&1; then
    echo ""
    echo "✅ 部署成功！"
    echo "   访问地址: http://<服务器IP>/"
    echo "   后续查看: docker compose ps / logs"
    echo "   配置 HTTPS: 见 docs/deploy.md 第五节"
    exit 0
  fi
  sleep 3
done

echo ""
echo "❌ 健康检查超时，请排查："
echo "   docker compose ps"
echo "   docker compose logs backend"
exit 1
