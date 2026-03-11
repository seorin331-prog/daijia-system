# 代驾出行系统 - 统一多阶段构建 Dockerfile
# 构建微服务: docker build --build-arg MODULE_PATH=daijia-service/service-xxx -t daijia-xxx .
# 构建网关:   docker build --build-arg MODULE_PATH=daijia-gateway -t daijia-gateway .

ARG MODULE_PATH=daijia-service/service-auth

# =================== 构建阶段 ===================
FROM maven:3.9-eclipse-temurin-17-alpine AS builder

ARG MODULE_PATH

WORKDIR /app

# 复制 Maven 镜像配置（使用阿里云加速，解决容器内无法访问 Maven Central 的问题）
COPY maven-settings.xml /root/.m2/settings.xml

# 先复制所有 pom.xml 利用 Docker 层缓存
COPY pom.xml .
COPY daijia-common/pom.xml daijia-common/pom.xml
COPY daijia-common/common-core/pom.xml daijia-common/common-core/pom.xml
COPY daijia-common/common-redis/pom.xml daijia-common/common-redis/pom.xml
COPY daijia-common/common-security/pom.xml daijia-common/common-security/pom.xml
COPY daijia-api/pom.xml daijia-api/pom.xml
COPY daijia-api/api-driver/pom.xml daijia-api/api-driver/pom.xml
COPY daijia-api/api-order/pom.xml daijia-api/api-order/pom.xml
COPY daijia-api/api-passenger/pom.xml daijia-api/api-passenger/pom.xml
COPY daijia-api/api-map/pom.xml daijia-api/api-map/pom.xml
COPY daijia-api/api-rules/pom.xml daijia-api/api-rules/pom.xml
COPY daijia-gateway/pom.xml daijia-gateway/pom.xml
COPY daijia-service/pom.xml daijia-service/pom.xml
COPY daijia-service/service-auth/pom.xml daijia-service/service-auth/pom.xml
COPY daijia-service/service-driver/pom.xml daijia-service/service-driver/pom.xml
COPY daijia-service/service-passenger/pom.xml daijia-service/service-passenger/pom.xml
COPY daijia-service/service-order/pom.xml daijia-service/service-order/pom.xml
COPY daijia-service/service-map/pom.xml daijia-service/service-map/pom.xml
COPY daijia-service/service-rules/pom.xml daijia-service/service-rules/pom.xml
COPY daijia-service/service-payment/pom.xml daijia-service/service-payment/pom.xml
COPY daijia-service/service-dispatch/pom.xml daijia-service/service-dispatch/pom.xml
COPY daijia-service/service-system/pom.xml daijia-service/service-system/pom.xml
COPY daijia-service/service-monitor/pom.xml daijia-service/service-monitor/pom.xml

# 预下载依赖（仅 pom.xml 改变时才重新下载）
RUN mvn dependency:go-offline -B --no-transfer-progress 2>/dev/null || true

# 复制全部源码
COPY . .

# 构建指定模块（跳过测试）
RUN mvn clean package \
    -pl ${MODULE_PATH} \
    -am \
    -DskipTests \
    -B \
    --no-transfer-progress

# =================== 运行阶段 ===================
FROM eclipse-temurin:17-jre-alpine

ARG MODULE_PATH

# 安装工具并设置时区
RUN apk add --no-cache curl tzdata && \
    cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo "Asia/Shanghai" > /etc/timezone && \
    apk del tzdata

WORKDIR /app

COPY --from=builder /app/${MODULE_PATH}/target/*.jar app.jar

# JVM 优化参数（适合容器环境）
ENV JAVA_OPTS="-Xms256m -Xmx512m \
    -XX:+UseContainerSupport \
    -XX:MaxRAMPercentage=75.0 \
    -XX:+UseG1GC \
    -XX:MaxGCPauseMillis=200 \
    -Djava.security.egd=file:/dev/./urandom"

EXPOSE 8800-8810

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
