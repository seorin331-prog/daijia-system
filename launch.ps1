Write-Host "=== 代驾系统启动器 ===" -ForegroundColor Cyan

# 1. 检查 Docker Desktop 是否在运行
$dockerRunning = $false
try {
    $result = & docker ps 2>&1
    if ($LASTEXITCODE -eq 0) { $dockerRunning = $true }
} catch {}

if (-not $dockerRunning) {
    Write-Host "[1/3] 启动 Docker Desktop..." -ForegroundColor Yellow
    Start-Process "C:\Program Files\Docker\Docker\Docker Desktop.exe"
    Write-Host "      等待 Docker 就绪（最多60秒）..." -ForegroundColor Gray
    $waited = 0
    while ($waited -lt 60) {
        Start-Sleep -Seconds 3
        $waited += 3
        try {
            $r = & docker ps 2>&1
            if ($LASTEXITCODE -eq 0) { $dockerRunning = $true; break }
        } catch {}
        Write-Host "      已等待 $waited 秒..." -ForegroundColor Gray
    }
}

if (-not $dockerRunning) {
    Write-Host "[错误] Docker 未能在60秒内就绪，请手动打开 Docker Desktop 后重试" -ForegroundColor Red
    Read-Host "按回车退出"
    exit 1
}

Write-Host "[1/3] Docker 已就绪 ✓" -ForegroundColor Green

# 2. 启动中间件容器
Write-Host "[2/3] 启动中间件（MySQL/Redis/Nacos/RabbitMQ...）" -ForegroundColor Yellow
Set-Location "C:\Users\25013\daijia-system"
& docker-compose up -d mysql mongodb redis rabbitmq nacos minio xxl-job-admin
Write-Host "      等待 Nacos 就绪（35秒）..." -ForegroundColor Gray
Start-Sleep -Seconds 35
Write-Host "[2/3] 中间件已启动 ✓" -ForegroundColor Green

# 3. 启动所有 Java 微服务
Write-Host "[3/3] 启动所有微服务..." -ForegroundColor Yellow
$java = "C:\Users\25013\.jdks\graalvm-jdk-17.0.12\bin\java.exe"
$root = "C:\Users\25013\daijia-system"
$services = @(
    "daijia-service\service-auth\target\service-auth-1.0.0.jar",
    "daijia-service\service-passenger\target\service-passenger-1.0.0.jar",
    "daijia-service\service-driver\target\service-driver-1.0.0.jar",
    "daijia-service\service-order\target\service-order-1.0.0.jar",
    "daijia-service\service-map\target\service-map-1.0.0.jar",
    "daijia-service\service-rules\target\service-rules-1.0.0.jar",
    "daijia-service\service-payment\target\service-payment-1.0.0.jar",
    "daijia-service\service-dispatch\target\service-dispatch-1.0.0.jar",
    "daijia-service\service-system\target\service-system-1.0.0.jar",
    "daijia-gateway\target\daijia-gateway-1.0.0.jar"
)
foreach ($jar in $services) {
    $name = (Split-Path $jar -Leaf) -replace "-1.0.0.jar",""
    Write-Host "      启动 $name" -ForegroundColor Cyan
    Start-Process $java -ArgumentList "-jar", "$root\$jar" -WindowStyle Minimized
    Start-Sleep -Seconds 2
}

Write-Host ""
Write-Host "[3/3] 所有服务已启动 ✓" -ForegroundColor Green
Write-Host ""
Write-Host "请等待 30 秒让服务注册到 Nacos，然后刷新微信开发者工具。" -ForegroundColor White
Write-Host "验证命令：netstat -ano | findstr LISTENING | findstr "" :880""  -ForegroundColor Gray
Read-Host "按回车关闭此窗口"
