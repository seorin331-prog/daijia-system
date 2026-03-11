$BASE = "C:/Users/25013/daijia-system"
$LOGS = "$BASE/logs"
New-Item -ItemType Directory -Force -Path $LOGS | Out-Null

# ===== 覆盖参数（仅本地与 JAR 默认不同的配置）=====
# Redis 密码已设为 daijia@2024，与 JAR 默认一致，无需覆盖
# 禁用 Nacos gRPC 服务注册（Nacos 3.1.1 与 nacos-client 2.3.2 gRPC 不兼容）
$NO_DISC  = @("--spring.cloud.nacos.discovery.register-enabled=false")
$MYSQL    = @("--spring.datasource.password=1011")
$RABBIT   = @("--spring.rabbitmq.username=guest", "--spring.rabbitmq.password=guest")
$MINIO    = @("--minio.access-key=minioadmin", "--minio.secret-key=minioadmin")
# Redis 密码：已 set requirepass daijia@2024；service-system 的 JAR 是重新编译的（yml 里删了密码行），需显式传入
$REDIS    = @("--spring.data.redis.password=daijia@2024")
# service-monitor 无 MySQL，排除 DataSource 自动配置
$NO_DS    = @("--spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration,com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration,com.baomidou.mybatisplus.autoconfigure.MybatisPlusLanguageDriverAutoConfiguration")

function Start-SpringService {
    param($name, $extraArgs = @())
    $jar  = if ($name -eq "daijia-gateway") {
                "$BASE/daijia-gateway/target/daijia-gateway-1.0.0.jar"
            } else {
                "$BASE/daijia-service/$name/target/$name-1.0.0.jar"
            }
    $cfg  = if ($name -eq "daijia-gateway") {
                "$BASE/daijia-gateway/src/main/resources/"
            } else {
                "$BASE/daijia-service/$name/src/main/resources/"
            }
    $log    = "$LOGS/$name.log"
    $errlog = "$LOGS/$name-err.log"

    $args = @("-Xmx300m", "-jar", $jar,
              "--spring.config.additional-location=file:$cfg") + $extraArgs

    Remove-Item $log    -Force -ErrorAction SilentlyContinue
    Remove-Item $errlog -Force -ErrorAction SilentlyContinue

    $proc = Start-Process -FilePath "java" -ArgumentList $args `
                -NoNewWindow `
                -RedirectStandardOutput $log `
                -RedirectStandardError  $errlog `
                -PassThru
    Write-Host "[$($proc.Id)] $name" -ForegroundColor Green
    return $proc
}

Write-Host "=== 启动 10 个后端服务 ===" -ForegroundColor Cyan

Start-SpringService "service-auth"      ($NO_DISC + $MYSQL)
Start-Sleep 3
Start-SpringService "service-passenger" ($NO_DISC + $MYSQL)
Start-Sleep 3
Start-SpringService "service-order"     ($NO_DISC + $MYSQL + $RABBIT)
Start-Sleep 3
Start-SpringService "service-driver"    ($NO_DISC + $MYSQL + $RABBIT + $MINIO)
Start-Sleep 3
Start-SpringService "service-map"       ($NO_DISC)
Start-Sleep 3
Start-SpringService "service-rules"     ($NO_DISC)
Start-Sleep 3
Start-SpringService "service-payment"   ($NO_DISC + $MYSQL + $RABBIT)
Start-Sleep 3
Start-SpringService "service-dispatch"  ($NO_DISC + $RABBIT)
Start-Sleep 3
Start-SpringService "service-system"    ($NO_DISC + $MYSQL + $REDIS)
Start-Sleep 3
Start-SpringService "service-monitor"   ($NO_DISC + $NO_DS + $RABBIT + $MINIO)
Start-Sleep 3

Write-Host ""
Write-Host "=== 等待 30s，服务完成启动 ===" -ForegroundColor Yellow
Start-Sleep 30

Write-Host ""
Write-Host "=== 启动 Gateway ===" -ForegroundColor Cyan
Start-SpringService "daijia-gateway" @()

Write-Host ""
Write-Host "=== 全部启动完成！Gateway 监听 http://localhost:8800 ===" -ForegroundColor Green
