# Import daijia-common.yml into Nacos
$nacosUrl = "http://localhost:8848"

# Try login first (may be disabled)
$token = ""
try {
    $login = Invoke-RestMethod -Uri "$nacosUrl/nacos/v1/auth/login" -Method POST -Body "username=nacos&password=nacos" -ContentType "application/x-www-form-urlencoded"
    $token = $login.accessToken
    Write-Host "Nacos auth token: $token" -ForegroundColor Green
} catch {
    Write-Host "Nacos auth not required or failed, proceeding without token" -ForegroundColor Yellow
}

# Create daijia namespace if not exists
try {
    $body = "customNamespaceId=daijia&namespaceName=daijia&namespaceDesc=daijia"
    if ($token) { $body += "&accessToken=$token" }
    Invoke-RestMethod -Uri "$nacosUrl/nacos/v1/console/namespaces" -Method POST -Body $body -ContentType "application/x-www-form-urlencoded" | Out-Null
    Write-Host "Namespace daijia created/exists" -ForegroundColor Green
} catch {
    Write-Host "Namespace daijia already exists" -ForegroundColor Yellow
}

Start-Sleep -Seconds 1

# daijia-common.yml content
$commonYml = @'
spring:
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
    com.daijia: debug
'@

function Import-NacosConfig {
    param($dataId, $content, $group = "DEFAULT_GROUP")
    $encoded = [System.Web.HttpUtility]::UrlEncode($content)
    $body = "tenant=daijia&dataId=$dataId&group=$group&type=yaml&content=$encoded"
    if ($token) { $body += "&accessToken=$token" }
    try {
        $result = Invoke-RestMethod -Uri "$nacosUrl/nacos/v1/cs/configs" -Method POST -Body $body -ContentType "application/x-www-form-urlencoded"
        Write-Host "  [OK] $dataId -> $result" -ForegroundColor Green
    } catch {
        Write-Host "  [FAIL] $dataId : $($_.Exception.Message)" -ForegroundColor Red
    }
}

Add-Type -AssemblyName System.Web

Write-Host "Importing Nacos configs..." -ForegroundColor Cyan
Import-NacosConfig -dataId "daijia-common.yml" -content $commonYml

Write-Host ""
Write-Host "Done. Verifying..." -ForegroundColor Cyan
$check = Invoke-RestMethod -Uri "$nacosUrl/nacos/v1/cs/configs?tenant=daijia&pageNo=1&pageSize=20&search=accurate&dataId=daijia-common.yml&group=DEFAULT_GROUP" -ErrorAction SilentlyContinue
Write-Host "Config count in daijia namespace: $($check.totalCount)"
