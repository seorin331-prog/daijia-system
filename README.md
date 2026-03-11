# 代驾出行系统

> 基于 JavaEE 的代驾出行系统设计与实现

## 技术架构

### 后端
| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | 编程语言（运行时需要 JRE 17+） |
| Spring Boot | 3.2.5 | 基础框架 |
| Spring Cloud | 2023.0.1 | 微服务框架 |
| Spring Cloud Alibaba | 2023.0.1.0 | Nacos/Sentinel |
| MyBatis Plus | 3.5.7 | ORM框架 |
| MySQL | 8.0 | 关系型数据库 |
| MongoDB | 7.0 | 非关系型数据库（轨迹/监控） |
| Redis | 7.2 | 缓存/Geo定位 |
| RabbitMQ | 3.12 | 消息队列 |
| Seata | 2.0 | 分布式事务 |
| Drools | 8.44 | 计费规则引擎 |
| Redisson | 3.27 | 分布式锁 |
| XXL-JOB | 2.4.1 | 分布式调度 |
| MinIO | 最新 | 对象存储 |
| Knife4j | 4.4 | API文档 |

### 前端
| 技术 | 说明 |
|------|------|
| Vue.js 3.x | 管理后台框架 |
| Element Plus | UI组件库 |
| Pinia | 状态管理 |
| Vue Router 4 | 路由 |
| Vite 5 | 构建工具 |
| uni-app | 微信小程序 |
| ECharts | 数据可视化 |

## 微服务架构

```
daijia-gateway (8800)         # API网关 - JWT认证/路由/限流
├── service-auth (8801)       # 认证服务 - 微信登录/JWT
├── service-passenger (8802)  # 乘客服务 - 乘客信息管理
├── service-order (8803)      # 订单服务 - 核心业务
├── service-driver (8804)     # 司机服务 - 司机/认证/位置
├── service-map (8805)        # 地图服务 - 腾讯地图路径规划
├── service-rules (8806)      # 规则引擎 - Drools计费
├── service-payment (8807)    # 支付服务 - 微信沙箱支付/分账模拟
├── service-dispatch (8808)   # 调度服务 - Redis Geo/XXL-JOB
├── service-system (8809)     # 系统管理 - RBAC/日志/报表
└── service-monitor (8810)    # 监控服务 - 录音/轨迹/审核
```

## 核心功能模块

### 1. 用户认证模块
- 乘客/司机微信小程序授权登录（OpenID获取）
- JWT Token生成/刷新/注销
- Redis缓存Token，支持踢出
- 乘客手机号绑定
- 司机资质审核流程

### 2. 订单预处理模块
- 腾讯地图API路径规划（驾车模式）
- 起点/终点坐标解析
- 预估里程、时间计算
- **Drools规则引擎**计算代驾费用：
  - 起步费: 3km内30元
  - 里程费: 超出3km后3元/km
  - 等候费: 超5分钟后1元/分钟
  - 远途费: 超50km后0.5元/km
  - 夜间费: 23:00-06:00 附加5元

### 3. 订单调度模块
- **Redis Geo** 查询5km范围内空闲司机
- **XXL-JOB** 分布式调度每5秒扫描推单
- 推单记录防重复推送
- **Redisson分布式锁** 防止订单超售
- 超时60秒自动取消

### 4. 订单执行模块
- 司乘同显（实时定位3秒更新）
- 司机到达确认
- 车辆信息录入（车牌/品牌）
- **MongoDB** 存储代驾轨迹（TrackPoint）
- 代驾过程录音上传（MinIO）
- 文本内容审核 + 风险关键词检测

### 5. 支付模块（微信沙箱模拟）

系统采用沙箱模式模拟微信支付流程，无需真实商户资质：

- 用户点击支付后调用 `POST /payment/sandbox-callback?orderId=xxx`
- 系统直接在本地完成支付状态更新，生成 `SANDBOX_TX_{orderId}_{timestamp}` 事务ID
- **Seata AT模式** 保证分布式事务一致性（`@GlobalTransactional`）
- 支付完成后自动执行：
  - 更新订单状态为已支付
  - 生成 `payment_info` 支付记录
  - 触发分账流程（RabbitMQ消息）

平台分账规则：
- 平台服务费 **20%** → `order_profit_sharing` 表
- 司机收入 **80%** → `driver_wallet` 表

查询支付状态：`GET /payment/status?orderId=xxx`

### 6. 系统管理模块
- **RBAC模型**: 超级管理员/运营/乘客/司机四角色
- 菜单/权限树管理
- 操作日志AOP记录
- **Apache POI** Excel导出（订单/用户报表）
- 仪表盘统计（订单趋势/收入/司机分布）

### 7. 异步编排模块
- **CompletableFuture** 并行计算账单：
  - 里程费计算 ‖ 等候费计算 ‖ 远途费计算 ‖ 夜间费计算
  - 4项并行，最终汇总

## 数据库设计

### MySQL (关系型)
| 表名 | 说明 |
|------|------|
| passenger_info | 乘客信息表 |
| driver_info | 司机信息表 |
| driver_auth | 司机认证表 |
| order_info | 订单表（核心） |
| order_bill | 订单账单表 |
| order_profit_sharing | 分账记录表 |
| payment_info | 支付记录表 |
| fee_rule | 计费规则表 |
| driver_wallet | 司机钱包表 |
| order_comment | 订单评价表 |
| sys_user | 系统用户表 |
| sys_role | 角色表 |
| sys_menu | 菜单权限表 |
| sys_operation_log | 操作日志表 |

### MongoDB (非关系型)
| 集合 | 说明 |
|------|------|
| location_track | 代驾GPS轨迹（TTL 90天） |
| monitor_record | 监控录音/审核记录（TTL 180天） |
| push_message | 消息推送记录 |
| sys_config | 系统配置 |
| driver_statistics | 司机统计 |
| order_change_log | 订单变更日志 |

---

## 快速启动（Docker Compose 全容器化部署）

### 前提条件

- **Docker Desktop** 已安装并运行（Windows/Mac/Linux）
- **Git** 已克隆项目
- （可选）**Maven 3.9+** + **Java 17** 用于重新编译

### 一键部署

```bash
# 启动 Docker Desktop 后执行：
bash deploy.sh
```

deploy.sh 会自动完成：构建 JAR（如有 Maven）→ 启动中间件 → 导入 Nacos 配置 → 构建镜像 → 启动所有服务。

---

### 手动部署步骤

#### 步骤 1：（可选）重新编译

如果修改了源码，需要重新打包 JAR：

```bash
# Maven Wrapper 路径（Windows）
MVN="$HOME/.m2/wrapper/dists/apache-maven-3.9.11-bin/*/bin/mvn"

# 全量构建
$MVN -f pom.xml clean package -DskipTests -B

# 或只构建修改的模块
$MVN -f pom.xml clean package -DskipTests -B \
  -pl "daijia-common,daijia-api/api-order,daijia-service/service-order,daijia-service/service-payment" \
  -am
```

> **注意（Java 25 用户）**：pom.xml 中 `lombok.version` 已设为 `1.18.40` 以支持 Java 25 编译。

#### 步骤 2：启动基础中间件

```bash
cd /path/to/daijia-system

docker compose up -d mysql mongodb redis rabbitmq nacos minio xxl-job seata-server
```

等待 Nacos 就绪（约20-30秒）：
```bash
# 验证 Nacos 健康
curl http://localhost:8848/nacos/v1/console/health/liveness
```

#### 步骤 3：导入 Nacos 配置

**方式 A：PowerShell 脚本（推荐）**
```powershell
# 在 PowerShell 中执行
powershell -ExecutionPolicy Bypass -File import-nacos-config.ps1
```

**方式 B：Nacos Web 控制台手动导入**
1. 访问 http://localhost:8848/nacos（账号 nacos/nacos）
2. 新建命名空间，ID = `daijia`，名称 = `daijia`
3. 切换到 `daijia` 命名空间
4. 新建配置：Data ID = `daijia-common.yml`，Group = `DEFAULT_GROUP`，类型 = `YAML`
5. 粘贴 `nacos-config/daijia-common.yml` 中的内容（去掉注释行）

#### 步骤 4：构建镜像并启动微服务

```bash
# 构建所有服务镜像并启动（使用预编译 JAR）
docker compose up -d --build
```

首次构建约需 3-5 分钟（下载 eclipse-temurin:17-jre-alpine 基础镜像）。

#### 步骤 5：验证部署

```bash
# 查看所有容器状态
docker compose ps

# 检查网关是否响应
curl http://localhost:8800/actuator/health

# 查看微服务日志
docker logs daijia-service-order -f
```

---

## 访问地址

| 服务 | 地址 | 账号/密码 |
|------|------|-----------|
| 管理后台 | http://localhost | admin / admin123 |
| API 文档 | http://localhost:8800/doc.html | - |
| Nacos 控制台 | http://localhost:8848/nacos | nacos / nacos |
| RabbitMQ 控制台 | http://localhost:15672 | daijia / daijia@2024 |
| MinIO 控制台 | http://localhost:9001 | daijia / daijia@2024 |
| XXL-JOB 控制台 | http://localhost:8080/xxl-job-admin | admin / 123456 |
| MySQL | localhost:3307 | root / daijia@2024 |
| Redis | localhost:6379 | 密码: daijia@2024 |
| MongoDB | localhost:27017 | root / daijia@2024 |

---

## 构建策略说明

项目采用**预编译 JAR + Docker**的构建方案：

```
Dockerfile.prebuilt   ← 微服务/网关镜像（从宿主机 JAR 复制，快速）
frontend/daijia-admin/Dockerfile ← 管理前端镜像（Node 构建）
```

所有微服务镜像通过以下方式构建：
```bash
docker build --build-arg MODULE_PATH=daijia-service/service-order \
  -f Dockerfile.prebuilt -t daijia/service-order:latest .
```

`docker compose up --build` 会自动处理以上过程。

---

## 中间件密码一览

| 中间件 | 用户名 | 密码 |
|--------|--------|------|
| MySQL | root | daijia@2024 |
| MongoDB | root | daijia@2024 |
| Redis | - | daijia@2024 |
| RabbitMQ | daijia | daijia@2024 |
| MinIO | daijia | daijia@2024 |

---

## 常见问题

### Nacos 启动后服务无法注册

需要先导入 `daijia-common.yml` 配置（步骤3），否则服务启动时会因缺少数据库/Redis配置而退出。

### 服务启动失败（日志报 ClassNotFoundException）

运行 `docker compose up --build` 重新构建镜像，确保使用最新 JAR。

### 端口冲突

检查本机是否有服务占用 3307/6379/8848/8800 等端口：
```bash
# Windows
netstat -ano | findstr :8800
```

### MongoDB 连接失败

MongoDB URI 中特殊字符需要 URL 编码：`@` → `%40`
docker-compose.yml 中已配置：`mongodb://root:daijia%402024@mongodb:27017/daijia_mongo?authSource=admin`

### 沙箱支付接口说明

本项目使用沙箱模式模拟微信支付，无需真实商户资质：
- 触发支付：`POST http://localhost:8800/payment/sandbox-callback?orderId={orderId}`
- 查询状态：`GET http://localhost:8800/payment/status?orderId={orderId}`

---

## 性能目标
- 核心接口响应 ≤ 3秒
- 高并发支持 300+ 用户同时在线
- 司乘定位同步延迟 ≤ 1秒（3秒轮询）
- 订单数据库索引：order_no / passenger_id / driver_id / order_status / create_time
