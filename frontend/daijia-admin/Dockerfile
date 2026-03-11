# 代驾出行系统 - 管理后台前端 Dockerfile

# =================== 构建阶段 ===================
FROM node:20-alpine AS builder

WORKDIR /app

# 复制 package.json 利用层缓存
COPY package*.json ./

# 安装依赖
RUN npm ci --legacy-peer-deps

# 复制源码并构建
COPY . .
RUN npm run build

# =================== 运行阶段 ===================
FROM nginx:1.25-alpine

# 复制构建产物
COPY --from=builder /app/dist /usr/share/nginx/html

# 复制 nginx 配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
