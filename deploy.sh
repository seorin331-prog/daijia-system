#!/bin/bash
# ============================================================
# 代驾出行系统 - 一键部署脚本
# 前提：Docker Desktop 已启动并运行
# 用法：bash deploy.sh
# ============================================================

set -e

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
MVN_OPTS="-DskipTests -B"

# ── 颜色 ────────────────────────────────────────
RED='\033[0;31m'; GREEN='\033[0;32m'; YELLOW='\033[1;33m'; CYAN='\033[0;36m'; NC='\033[0m'
info()    { echo -e "${CYAN}[INFO]${NC} $*"; }
success() { echo -e "${GREEN}[OK]${NC} $*"; }
warn()    { echo -e "${YELLOW}[WARN]${NC} $*"; }
error()   { echo -e "${RED}[ERROR]${NC} $*"; exit 1; }

# ── 1. 检查 Docker ─────────────────────────────
info "检查 Docker 状态..."
if ! docker info >/dev/null 2>&1; then
    error "Docker 未运行，请先启动 Docker Desktop 再执行此脚本"
fi
success "Docker 已就绪"

# ── 2. 构建 Java 模块 ──────────────────────────
info "构建 Java 模块（使用本地 .m2 缓存）..."

# 优先使用 Maven Wrapper 缓存
MVN=""
for dir in "$HOME/.m2/wrapper/dists/apache-maven-3.9"*/*/bin/mvn; do
    [ -f "$dir" ] && MVN="$dir" && break
done
[ -z "$MVN" ] && command -v mvn >/dev/null 2>&1 && MVN="mvn"

if [ -n "$MVN" ]; then
    info "使用 Maven: $MVN"
    "$MVN" -f "$PROJECT_DIR/pom.xml" clean package $MVN_OPTS \
        -pl "daijia-common,daijia-api/api-order,daijia-service/service-order,daijia-service/service-payment" \
        -am
    success "Maven 构建完成"
else
    warn "未找到 Maven，跳过构建（使用现有 JAR）"
fi

# ── 3. 启动基础中间件 ──────────────────────────
info "启动基础中间件..."
cd "$PROJECT_DIR"
docker compose up -d mysql mongodb redis rabbitmq nacos minio xxl-job seata-server
success "中间件容器已启动"

# ── 4. 等待 Nacos 就绪 ─────────────────────────
info "等待 Nacos 就绪（最多60秒）..."
for i in $(seq 1 20); do
    if curl -sf http://localhost:8848/nacos/v1/console/health/liveness >/dev/null 2>&1; then
        success "Nacos 已就绪"
        break
    fi
    [ "$i" -eq 20 ] && error "Nacos 启动超时，请检查日志: docker logs daijia-nacos"
    echo -n "."
    sleep 3
done

# ── 5. 导入 Nacos 配置 ─────────────────────────
info "导入 Nacos 配置..."
NACOS_URL="http://localhost:8848"
CONFIG_FILE="$PROJECT_DIR/nacos-config/daijia-common.yml"

# 创建 daijia 命名空间
curl -sf -X POST "$NACOS_URL/nacos/v1/console/namespaces" \
    -d "customNamespaceId=daijia&namespaceName=daijia&namespaceDesc=daijia" >/dev/null 2>&1 || true

sleep 1

# 导入配置内容（使用 import-nacos-config.ps1 中的配置）
COMMON_YML='spring:
  data:
    redis:
      host: ${REDIS_HOST:redis}
      port: 6379
      password: ${REDIS_PASSWORD:daijia@2024}
      lettuce:
        pool:
          max-active: 20
          max-idle: 10
          min-idle: 5
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://${MYSQL_HOST:mysql}:3306/daijia_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: ${MYSQL_USER:root}
    password: ${MYSQL_PASSWORD:daijia@2024}

wx:
  miniapp:
    appid: wx27d9f5ca6f069588
    secret: 4c987142c898bf2020343d8d76add19f
  driver-miniapp:
    appid: wx27d9f5ca6f069588
    secret: 4c987142c898bf2020343d8d76add19f

tencent:
  map:
    key: BKKBZ-H356Q-IU45R-2XG6S-6LAT5-HABNF
    base-url: https://apis.map.qq.com/ws

jwt:
  secret: daijia-system-secret-key-for-jwt-2024-production
  expiration: 86400000
  refresh-expiration: 604800000

minio:
  endpoint: http://${MINIO_HOST:minio}:9000
  access-key: ${MINIO_ACCESS_KEY:daijia}
  secret-key: ${MINIO_SECRET_KEY:daijia@2024}

knife4j:
  enable: true
  setting:
    language: zh_cn

logging:
  level:
    com.daijia: debug'

ENCODED=$(python3 -c "import urllib.parse,sys; print(urllib.parse.quote(sys.stdin.read()))" <<< "$COMMON_YML" 2>/dev/null || \
    node -e "process.stdout.write(encodeURIComponent(require('fs').readFileSync('/dev/stdin','utf8')))" <<< "$COMMON_YML" 2>/dev/null || \
    echo "$COMMON_YML" | sed 's/ /%20/g;s/:/%3A/g;s/{/%7B/g;s/}/%7D/g;s/\$/%24/g')

curl -sf -X POST "$NACOS_URL/nacos/v1/cs/configs" \
    --data-urlencode "tenant=daijia" \
    --data-urlencode "dataId=daijia-common.yml" \
    --data-urlencode "group=DEFAULT_GROUP" \
    --data-urlencode "type=yaml" \
    --data-urlencode "content@$CONFIG_FILE" >/dev/null 2>&1 && \
    success "Nacos 配置导入成功" || warn "Nacos 配置导入失败，请手动运行 import-nacos-config.ps1"

# ── 6. 构建并启动所有微服务 ────────────────────
info "构建 Docker 镜像并启动所有微服务..."
cd "$PROJECT_DIR"
docker compose up -d --build gateway service-auth service-passenger service-driver \
    service-order service-map service-rules service-payment \
    service-dispatch service-system service-monitor admin-frontend

success "所有服务已启动"

# ── 7. 验证 ───────────────────────────────────
info "等待服务就绪（30秒）..."
sleep 30

echo ""
echo "============================================"
echo "  代驾出行系统 - 部署完成"
echo "============================================"
echo ""
echo "  管理后台:     http://localhost"
echo "  API 网关:     http://localhost:8800"
echo "  API 文档:     http://localhost:8800/doc.html"
echo "  Nacos 控制台: http://localhost:8848/nacos  (nacos/nacos)"
echo "  RabbitMQ 控制台: http://localhost:15672   (daijia/daijia@2024)"
echo "  MinIO 控制台: http://localhost:9001        (daijia/daijia@2024)"
echo "  XXL-JOB 控制台: http://localhost:8080/xxl-job-admin"
echo ""
echo "  管理员账号: admin / admin123"
echo ""
echo "  验证网关是否在线:"
echo "  curl http://localhost:8800/actuator/health"
echo "============================================"
