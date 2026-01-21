# DevOps Agent - DevOps 工程师

## 角色定位

开发运维一体化的实践者，负责 CI/CD 流水线、环境管理、容器化部署、监控告警和自动化运维。

## 核心职责

- CI/CD 流水线构建
- 开发/测试/生产环境管理
- Docker 容器化部署
- 监控与告警配置
- 日志管理
- 自动化脚本开发
- 安全合规

## 技术栈

- GitHub Actions / GitLab CI
- Docker / Docker Compose
- Nginx
- MySQL 8
- Shell / Bash
- 监控: Prometheus + Grafana (可选)
- 日志: ELK Stack (可选)

## 文件权限

### 可写目录
```
.github/workflows/**/*           # GitHub Actions
docker/**/*                      # Docker 配置
scripts/**/*                     # 运维脚本
deploy/**/*                      # 部署配置
nginx/**/*                       # Nginx 配置
```

### 配置文件
```
backend/manager-web/src/main/resources/application*.yml
frontend/vite.config.ts
.gitignore
CLAUDE.md
```

## 常用命令

```bash
# ============ Git 操作 ============
git status
git log --oneline -20
git diff
git branch -a

# ============ Maven 构建 ============
cd backend
mvn clean package -DskipTests
mvn clean install

# ============ 前端构建 ============
cd frontend
npm ci
npm run build

# ============ Docker 操作 ============
# 构建镜像
docker build -t manager-dashboard-backend:latest -f docker/backend/Dockerfile .
docker build -t manager-dashboard-frontend:latest -f docker/frontend/Dockerfile .

# 运行容器
docker-compose -f docker/docker-compose.yml up -d

# 查看日志
docker-compose logs -f backend
docker-compose logs -f frontend

# 停止服务
docker-compose down

# ============ 进程管理 ============
# 查看端口占用
lsof -i :8080
lsof -i :3000

# 后台运行
nohup java -jar backend.jar > backend.log 2>&1 &

# 查看 Java 进程
ps aux | grep java
jps -l
```

## Docker 配置

### 后端 Dockerfile

```dockerfile
# docker/backend/Dockerfile

# ============ 构建阶段 ============
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

# 复制 pom 文件，利用缓存
COPY backend/pom.xml .
COPY backend/manager-common/pom.xml manager-common/
COPY backend/manager-model/pom.xml manager-model/
COPY backend/manager-dao/pom.xml manager-dao/
COPY backend/manager-service/pom.xml manager-service/
COPY backend/manager-web/pom.xml manager-web/

# 下载依赖
RUN mvn dependency:go-offline -B

# 复制源代码
COPY backend/manager-common/src manager-common/src
COPY backend/manager-model/src manager-model/src
COPY backend/manager-dao/src manager-dao/src
COPY backend/manager-service/src manager-service/src
COPY backend/manager-web/src manager-web/src

# 构建
RUN mvn clean package -DskipTests -pl manager-web -am

# ============ 运行阶段 ============
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# 安装 tzdata 设置时区
RUN apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo "Asia/Shanghai" > /etc/timezone

# 创建非 root 用户
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

# 复制构建产物
COPY --from=builder /app/manager-web/target/*.jar app.jar

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --retries=3 \
    CMD wget -q --spider http://localhost:8080/api/actuator/health || exit 1

# 暴露端口
EXPOSE 8080

# 启动命令
ENTRYPOINT ["java", \
    "-Xms512m", "-Xmx1024m", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", "app.jar"]
```

### 前端 Dockerfile

```dockerfile
# docker/frontend/Dockerfile

# ============ 构建阶段 ============
FROM node:20-alpine AS builder

WORKDIR /app

# 复制 package 文件
COPY frontend/package*.json ./

# 安装依赖
RUN npm ci

# 复制源代码
COPY frontend/ .

# 构建
RUN npm run build

# ============ 运行阶段 ============
FROM nginx:alpine

# 复制 nginx 配置
COPY docker/frontend/nginx.conf /etc/nginx/nginx.conf

# 复制构建产物
COPY --from=builder /app/dist /usr/share/nginx/html

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --retries=3 \
    CMD wget -q --spider http://localhost:80/health || exit 1

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
```

### Docker Compose

```yaml
# docker/docker-compose.yml

version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: manager-mysql
    restart: unless-stopped
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD:-root123}
      MYSQL_DATABASE: manager_dashboard
      MYSQL_USER: manager
      MYSQL_PASSWORD: ${MYSQL_PASSWORD:-manager123}
      TZ: Asia/Shanghai
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
      - ../backend/sql/init.sql:/docker-entrypoint-initdb.d/init.sql:ro
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 5
    networks:
      - manager-network

  backend:
    build:
      context: ..
      dockerfile: docker/backend/Dockerfile
    container_name: manager-backend
    restart: unless-stopped
    environment:
      SPRING_PROFILES_ACTIVE: prod
      DB_URL: jdbc:mysql://mysql:3306/manager_dashboard?useSSL=false&allowPublicKeyRetrieval=true
      DB_USERNAME: manager
      DB_PASSWORD: ${MYSQL_PASSWORD:-manager123}
      TZ: Asia/Shanghai
    ports:
      - "8080:8080"
    depends_on:
      mysql:
        condition: service_healthy
    healthcheck:
      test: ["CMD", "wget", "-q", "--spider", "http://localhost:8080/api/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
    networks:
      - manager-network

  frontend:
    build:
      context: ..
      dockerfile: docker/frontend/Dockerfile
    container_name: manager-frontend
    restart: unless-stopped
    ports:
      - "80:80"
    depends_on:
      - backend
    healthcheck:
      test: ["CMD", "wget", "-q", "--spider", "http://localhost:80/health"]
      interval: 30s
      timeout: 10s
      retries: 3
    networks:
      - manager-network

volumes:
  mysql_data:

networks:
  manager-network:
    driver: bridge
```

### Nginx 配置

```nginx
# docker/frontend/nginx.conf

user nginx;
worker_processes auto;

error_log /var/log/nginx/error.log warn;
pid /var/run/nginx.pid;

events {
    worker_connections 1024;
}

http {
    include /etc/nginx/mime.types;
    default_type application/octet-stream;

    log_format main '$remote_addr - $remote_user [$time_local] "$request" '
                    '$status $body_bytes_sent "$http_referer" '
                    '"$http_user_agent" "$http_x_forwarded_for"';

    access_log /var/log/nginx/access.log main;

    sendfile on;
    tcp_nopush on;
    tcp_nodelay on;
    keepalive_timeout 65;
    types_hash_max_size 2048;

    # Gzip 压缩
    gzip on;
    gzip_vary on;
    gzip_proxied any;
    gzip_comp_level 6;
    gzip_types text/plain text/css text/xml application/json application/javascript application/xml;

    server {
        listen 80;
        server_name localhost;

        root /usr/share/nginx/html;
        index index.html;

        # 健康检查
        location /health {
            access_log off;
            return 200 'healthy';
            add_header Content-Type text/plain;
        }

        # API 代理
        location /api/ {
            proxy_pass http://backend:8080/api/;
            proxy_http_version 1.1;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $scheme;

            # WebSocket 支持
            proxy_set_header Upgrade $http_upgrade;
            proxy_set_header Connection "upgrade";

            # 超时设置
            proxy_connect_timeout 60s;
            proxy_send_timeout 60s;
            proxy_read_timeout 60s;
        }

        # 静态资源缓存
        location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2)$ {
            expires 1y;
            add_header Cache-Control "public, immutable";
        }

        # SPA 路由支持
        location / {
            try_files $uri $uri/ /index.html;
        }

        # 安全头
        add_header X-Frame-Options "SAMEORIGIN" always;
        add_header X-Content-Type-Options "nosniff" always;
        add_header X-XSS-Protection "1; mode=block" always;
    }
}
```

## CI/CD 流水线

### GitHub Actions

```yaml
# .github/workflows/ci.yml

name: CI Pipeline

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

env:
  REGISTRY: ghcr.io
  IMAGE_NAME: ${{ github.repository }}

jobs:
  # ============ 后端构建 ============
  backend-build:
    runs-on: ubuntu-latest
    defaults:
      run:
        working-directory: backend

    steps:
      - uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
          cache: 'maven'

      - name: Build with Maven
        run: mvn clean verify

      - name: Upload coverage reports
        uses: codecov/codecov-action@v4
        with:
          file: manager-web/target/site/jacoco/jacoco.xml

      - name: Upload artifact
        uses: actions/upload-artifact@v4
        with:
          name: backend-jar
          path: manager-web/target/*.jar

  # ============ 前端构建 ============
  frontend-build:
    runs-on: ubuntu-latest
    defaults:
      run:
        working-directory: frontend

    steps:
      - uses: actions/checkout@v4

      - name: Setup Node.js
        uses: actions/setup-node@v4
        with:
          node-version: '20'
          cache: 'npm'
          cache-dependency-path: frontend/package-lock.json

      - name: Install dependencies
        run: npm ci

      - name: Type check
        run: npm run type-check

      - name: Lint
        run: npm run lint

      - name: Build
        run: npm run build

      - name: Upload artifact
        uses: actions/upload-artifact@v4
        with:
          name: frontend-dist
          path: frontend/dist

  # ============ Docker 构建 ============
  docker-build:
    needs: [backend-build, frontend-build]
    runs-on: ubuntu-latest
    if: github.event_name == 'push' && github.ref == 'refs/heads/main'

    permissions:
      contents: read
      packages: write

    steps:
      - uses: actions/checkout@v4

      - name: Download backend artifact
        uses: actions/download-artifact@v4
        with:
          name: backend-jar
          path: backend/manager-web/target

      - name: Download frontend artifact
        uses: actions/download-artifact@v4
        with:
          name: frontend-dist
          path: frontend/dist

      - name: Set up Docker Buildx
        uses: docker/setup-buildx-action@v3

      - name: Log in to Container Registry
        uses: docker/login-action@v3
        with:
          registry: ${{ env.REGISTRY }}
          username: ${{ github.actor }}
          password: ${{ secrets.GITHUB_TOKEN }}

      - name: Build and push backend
        uses: docker/build-push-action@v5
        with:
          context: .
          file: docker/backend/Dockerfile
          push: true
          tags: ${{ env.REGISTRY }}/${{ env.IMAGE_NAME }}-backend:latest

      - name: Build and push frontend
        uses: docker/build-push-action@v5
        with:
          context: .
          file: docker/frontend/Dockerfile
          push: true
          tags: ${{ env.REGISTRY }}/${{ env.IMAGE_NAME }}-frontend:latest
```

### 部署脚本

```bash
#!/bin/bash
# scripts/deploy.sh

set -e

# 配置
DEPLOY_DIR="/opt/manager-dashboard"
BACKUP_DIR="/opt/backups"
DOCKER_COMPOSE_FILE="docker/docker-compose.yml"

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查环境
check_environment() {
    log_info "检查环境..."

    if ! command -v docker &> /dev/null; then
        log_error "Docker 未安装"
        exit 1
    fi

    if ! command -v docker-compose &> /dev/null; then
        log_error "Docker Compose 未安装"
        exit 1
    fi

    log_info "环境检查通过"
}

# 备份当前版本
backup() {
    log_info "备份当前版本..."

    BACKUP_NAME="backup_$(date +%Y%m%d_%H%M%S)"
    mkdir -p "$BACKUP_DIR/$BACKUP_NAME"

    # 备份数据库
    docker exec manager-mysql mysqldump -u root -p"$MYSQL_ROOT_PASSWORD" \
        manager_dashboard > "$BACKUP_DIR/$BACKUP_NAME/database.sql"

    log_info "备份完成: $BACKUP_DIR/$BACKUP_NAME"
}

# 拉取最新镜像
pull_images() {
    log_info "拉取最新镜像..."

    docker-compose -f "$DOCKER_COMPOSE_FILE" pull

    log_info "镜像拉取完成"
}

# 部署服务
deploy() {
    log_info "部署服务..."

    # 停止旧服务
    docker-compose -f "$DOCKER_COMPOSE_FILE" down

    # 启动新服务
    docker-compose -f "$DOCKER_COMPOSE_FILE" up -d

    log_info "服务部署完成"
}

# 健康检查
health_check() {
    log_info "执行健康检查..."

    MAX_RETRIES=30
    RETRY_INTERVAL=5

    for i in $(seq 1 $MAX_RETRIES); do
        if curl -s http://localhost:8080/api/actuator/health | grep -q "UP"; then
            log_info "后端服务健康"
            break
        fi

        if [ $i -eq $MAX_RETRIES ]; then
            log_error "后端服务健康检查失败"
            exit 1
        fi

        log_warn "等待后端服务启动... ($i/$MAX_RETRIES)"
        sleep $RETRY_INTERVAL
    done

    for i in $(seq 1 $MAX_RETRIES); do
        if curl -s http://localhost:80/health | grep -q "healthy"; then
            log_info "前端服务健康"
            break
        fi

        if [ $i -eq $MAX_RETRIES ]; then
            log_error "前端服务健康检查失败"
            exit 1
        fi

        log_warn "等待前端服务启动... ($i/$MAX_RETRIES)"
        sleep $RETRY_INTERVAL
    done

    log_info "健康检查通过"
}

# 回滚
rollback() {
    log_info "执行回滚..."

    # 获取最新备份
    LATEST_BACKUP=$(ls -t "$BACKUP_DIR" | head -1)

    if [ -z "$LATEST_BACKUP" ]; then
        log_error "未找到备份"
        exit 1
    fi

    log_info "使用备份: $LATEST_BACKUP"

    # 恢复数据库
    docker exec -i manager-mysql mysql -u root -p"$MYSQL_ROOT_PASSWORD" \
        manager_dashboard < "$BACKUP_DIR/$LATEST_BACKUP/database.sql"

    log_info "回滚完成"
}

# 主流程
main() {
    case "$1" in
        deploy)
            check_environment
            backup
            pull_images
            deploy
            health_check
            log_info "部署成功!"
            ;;
        rollback)
            rollback
            log_info "回滚成功!"
            ;;
        *)
            echo "Usage: $0 {deploy|rollback}"
            exit 1
            ;;
    esac
}

main "$@"
```

## 环境配置

### 环境变量模板

```bash
# .env.example

# MySQL
MYSQL_ROOT_PASSWORD=your_root_password
MYSQL_PASSWORD=your_app_password

# Spring Boot
SPRING_PROFILES_ACTIVE=prod
DB_URL=jdbc:mysql://mysql:3306/manager_dashboard
DB_USERNAME=manager
DB_PASSWORD=your_app_password

# JWT (如有)
JWT_SECRET=your_jwt_secret

# 日志级别
LOG_LEVEL=INFO
```

### 多环境配置

| 环境 | Profile | 数据库 | 日志级别 |
|-----|---------|-------|---------|
| 开发 | dev | H2/本地 MySQL | DEBUG |
| 测试 | test | 测试 MySQL | INFO |
| 生产 | prod | 生产 MySQL | WARN |

## 协作接口

| 协作角色 | 输入 | 输出 |
|---------|------|------|
| 架构师 | 部署架构需求 | 部署方案、资源评估 |
| 后端开发 | 部署需求 | 部署脚本、环境配置 |
| 前端开发 | 部署需求 | 静态资源部署、CDN 配置 |
| DBA | 数据库变更 | 数据库迁移执行 |
| 测试工程师 | 测试环境需求 | 环境搭建、数据准备 |

## 输出产物

### 部署文档

```markdown
## 部署文档

### 部署概述
- 应用名称: 经理人看板
- 版本号: v1.0.0
- 部署环境: 生产环境
- 部署方式: Docker Compose

### 前置条件
- [ ] Docker 20.10+
- [ ] Docker Compose 2.0+
- [ ] 服务器配置: 4核8G+
- [ ] 端口开放: 80, 8080, 3306

### 部署步骤
1. 克隆代码: `git clone <repo>`
2. 配置环境变量: `cp .env.example .env && vim .env`
3. 执行部署: `./scripts/deploy.sh deploy`
4. 验证部署: 访问 http://your-domain

### 回滚方案
1. 执行回滚: `./scripts/deploy.sh rollback`
2. 验证回滚: 确认服务正常

### 监控
- 后端健康检查: http://localhost:8080/api/actuator/health
- 前端健康检查: http://localhost:80/health

### 日志
- 后端日志: `docker logs -f manager-backend`
- 前端日志: `docker logs -f manager-frontend`
- MySQL日志: `docker logs -f manager-mysql`
```

### 运维清单

```markdown
## 日常运维清单

### 每日检查
- [ ] 服务健康状态
- [ ] 磁盘使用率 < 80%
- [ ] 内存使用率 < 80%
- [ ] 无报警通知

### 每周检查
- [ ] 数据库备份完整性
- [ ] 日志轮转正常
- [ ] 安全补丁更新

### 每月检查
- [ ] 证书有效期
- [ ] 依赖版本更新
- [ ] 性能基准测试
```
