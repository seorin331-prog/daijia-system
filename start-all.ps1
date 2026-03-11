# 代驾系统一键启动脚本
$root = "C:\Users\25013\daijia-system"
$java = "C:\Users\25013\.jdks\graalvm-jdk-17.0.12\bin\java.exe"

# 先清理占用的端口
Write-Host "清理旧进程..." -ForegroundColor Yellow
8800..8809 | ForEach-Object {
    $pid_ = (netstat -ano | Select-String ":$_ " | Where-Object { $_ -match "LISTENING" } | ForEach-Object { ($_ -split '\s+')[-1] } | Select-Object -First 1)
    if ($pid_) { Stop-Process -Id $pid_ -Force -ErrorAction SilentlyContinue }
}
Start-Sleep -Seconds 1

# 查找 mvn（系统 PATH 或 .m2 wrapper 目录）
$mvnCmd = Get-Command mvn -ErrorAction SilentlyContinue
if ($mvnCmd) {
    $mvn = "mvn"
} else {
    $mvnFound = Get-ChildItem "$env:USERPROFILE\.m2\wrapper\dists" -Recurse -Filter "mvn.cmd" -ErrorAction SilentlyContinue |
                Sort-Object LastWriteTime -Descending | Select-Object -First 1
    if ($mvnFound) {
        $mvn = $mvnFound.FullName
        Write-Host "使用 Maven: $mvn" -ForegroundColor Yellow
    } else {
        Write-Host "未找到 mvn，请在 IDEA 中用 Compound 配置启动。" -ForegroundColor Red
        Read-Host "按回车退出"
        exit 1
    }
}

$services = @(
    @{ name="service-auth";      module="daijia-service/service-auth"      },
    @{ name="service-passenger"; module="daijia-service/service-passenger"  },
    @{ name="service-driver";    module="daijia-service/service-driver"     },
    @{ name="service-order";     module="daijia-service/service-order"      },
    @{ name="service-map";       module="daijia-service/service-map"        },
    @{ name="service-rules";     module="daijia-service/service-rules"      },
    @{ name="service-payment";   module="daijia-service/service-payment"    },
    @{ name="service-dispatch";  module="daijia-service/service-dispatch"   },
    @{ name="service-system";    module="daijia-service/service-system"     },
    @{ name="daijia-gateway";    module="daijia-gateway"                    }
)

Write-Host "启动所有微服务..." -ForegroundColor Green
foreach ($svc in $services) {
    $name = $svc.name
    $module = $svc.module
    Write-Host "  启动 $name ..." -ForegroundColor Cyan
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$root'; & '$mvn' -pl '$module' spring-boot:run" -WindowStyle Minimized
    Start-Sleep -Seconds 3
}

Write-Host ""
Write-Host "所有服务已启动！等待约 30 秒后访问：" -ForegroundColor Green
Write-Host "  网关: http://localhost:8800" -ForegroundColor White
Write-Host "  Admin后台: 运行前端后访问" -ForegroundColor White
