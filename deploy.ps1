# ============================================================
# 代驾出行系统 - 一键部署脚本（PowerShell 版）
# 用法：在项目目录下运行  powershell -ExecutionPolicy Bypass -File deploy.ps1
# ============================================================

$ErrorActionPreference = "Continue"
$ProjectDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ProjectDir

function Info($msg)    { Write-Host "[INFO] $msg" -ForegroundColor Cyan }
function OK($msg)      { Write-Host "[OK]   $msg" -ForegroundColor Green }
function Warn($msg)    { Write-Host "[WARN] $msg" -ForegroundColor Yellow }
function Err($msg)     { Write-Host "[ERR]  $msg" -ForegroundColor Red }

# 可执行文件路径
$DockerExe       = "C:\Program Files\Docker\Docker\resources\bin\docker.exe"
$DockerCompose   = "C:\Program Files\Docker\Docker\resources\bin\docker-compose.exe"
$DockerBuildx    = "C:\Program Files\Docker\cli-plugins\docker-buildx.exe"

# ── 1. 检查 Docker ─────────────────────────────────────────
Info "检查 Docker 状态..."
$dockerOk = $false
for ($i = 1; $i -le 30; $i++) {
    $result = & $DockerExe ps 2>&1
    if ($LASTEXITCODE -eq 0 -and ($result -match "CONTAINER|Up|Exited")) {
        $dockerOk = $true; break
    }
    Write-Host "  [$i/30] 等待Docker就绪（每3秒检查一次）..." -ForegroundColor Gray
    Start-Sleep -Seconds 3
}
if (-not $dockerOk) {
    Err "Docker 未就绪。请手动打开 Docker Desktop，等待系统托盘图标变绿后重新运行此脚本。"
    Read-Host "按回车退出"
    exit 1
}
OK "Docker 已就绪"

# ── 2. 更新已有容器的 JAR（绕过 build API 问题）─────────────
function Update-Container {
    param($ContainerName, $JarPath)
    $running = & $DockerExe ps --filter "name=$ContainerName" --format "{{.Names}}" 2>&1
    if ($running -match $ContainerName) {
        Info "  热更新 $ContainerName（docker cp + restart）..."
        & $DockerExe cp $JarPath "${ContainerName}:/app/app.jar" 2>&1 | Out-Null
        & $DockerExe restart $ContainerName 2>&1 | Out-Null
        OK "  $ContainerName 已更新并重启"
    } else {
        Warn "  $ContainerName 容器未运行，将在启动时使用新 JAR"
    }
}

# 检查修改过的服务容器是否在运行，如果是则热更新
Update-Container "daijia-service-order" "$ProjectDir\daijia-service\service-order\target\service-order-1.0.0.jar"
Update-Container "daijia-service-payment" "$ProjectDir\daijia-service\service-payment\target\service-payment-1.0.0.jar"

# ── 3. 启动基础中间件（如未运行）──────────────────────────────
Info "检查中间件状态..."
$running = & $DockerExe ps --format "{{.Names}}" 2>&1
$needMiddleware = $running -notmatch "daijia-mysql"

if ($needMiddleware) {
    Info "启动基础中间件..."
    & $DockerCompose -f "$ProjectDir\docker-compose.yml" up -d mysql mongodb redis rabbitmq nacos minio xxl-job seata-server
    OK "中间件容器已启动"

    # 等待 Nacos 就绪
    Info "等待 Nacos 就绪（最多90秒）..."
    for ($i = 1; $i -le 30; $i++) {
        try {
            $r = Invoke-WebRequest -Uri "http://localhost:8848/nacos/v1/console/health/liveness" -UseBasicParsing -TimeoutSec 3 -ErrorAction Stop
            if ($r.StatusCode -eq 200) { OK "Nacos 已就绪"; break }
        } catch {}
        Write-Host "  [$i/30] 等待Nacos..." -ForegroundColor Gray
        Start-Sleep -Seconds 3
    }

    # ── 4. 导入 Nacos 配置 ──────────────────────────────────
    Info "导入 Nacos 配置..."
    & powershell -ExecutionPolicy Bypass -File "$ProjectDir\import-nacos-config.ps1"
} else {
    OK "中间件已在运行，跳过启动"
}

# ── 5. 启动所有微服务（不重新 build 镜像）──────────────────
Info "启动所有微服务..."
& $DockerCompose -f "$ProjectDir\docker-compose.yml" up -d --no-build `
    gateway service-auth service-passenger service-driver `
    service-order service-map service-rules service-payment `
    service-dispatch service-system service-monitor admin-frontend

# ── 6. 等待服务注册 ─────────────────────────────────────────
Info "等待服务注册到 Nacos（25秒）..."
Start-Sleep -Seconds 25

# ── 7. 验证 ────────────────────────────────────────────────
Info "验证网关..."
try {
    $r = Invoke-WebRequest -Uri "http://localhost:8800/actuator/health" -UseBasicParsing -TimeoutSec 5 -ErrorAction Stop
    OK "网关响应正常 (HTTP $($r.StatusCode))"
} catch {
    Warn "网关暂未响应（服务可能仍在启动中，请稍候重试）"
}

Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  代驾出行系统 - 部署完成" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  管理后台:   http://localhost          (admin/admin123)" -ForegroundColor White
Write-Host "  API 网关:   http://localhost:8800" -ForegroundColor White
Write-Host "  API 文档:   http://localhost:8800/doc.html" -ForegroundColor White
Write-Host "  Nacos:      http://localhost:8848/nacos  (nacos/nacos)" -ForegroundColor White
Write-Host "  RabbitMQ:   http://localhost:15672       (daijia/daijia@2024)" -ForegroundColor White
Write-Host "  MinIO:      http://localhost:9001        (daijia/daijia@2024)" -ForegroundColor White
Write-Host "  XXL-JOB:    http://localhost:8080/xxl-job-admin" -ForegroundColor White
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "查看日志：docker logs daijia-service-order -f" -ForegroundColor Gray
