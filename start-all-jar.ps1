$java = "C:\Users\25013\.jdks\graalvm-jdk-17.0.12\bin\java.exe"
$root = "C:\Users\25013\daijia-system"

# Kill old processes on ports 8800-8809
Write-Host "Stopping old processes on ports 8800-8809..." -ForegroundColor Yellow
8800..8809 | ForEach-Object {
    $p = (netstat -ano | Select-String ":$_ " | Where-Object { $_ -match "LISTENING" } | ForEach-Object { ($_ -split '\s+')[-1] } | Select-Object -First 1)
    if ($p) { Stop-Process -Id $p -Force -ErrorAction SilentlyContinue }
}
Start-Sleep -Seconds 2

$services = @(
    @{ name="service-auth";      jar="$root\daijia-service\service-auth\target\service-auth-1.0.0.jar"           },
    @{ name="service-passenger"; jar="$root\daijia-service\service-passenger\target\service-passenger-1.0.0.jar" },
    @{ name="service-driver";    jar="$root\daijia-service\service-driver\target\service-driver-1.0.0.jar"       },
    @{ name="service-order";     jar="$root\daijia-service\service-order\target\service-order-1.0.0.jar"         },
    @{ name="service-map";       jar="$root\daijia-service\service-map\target\service-map-1.0.0.jar"             },
    @{ name="service-rules";     jar="$root\daijia-service\service-rules\target\service-rules-1.0.0.jar"         },
    @{ name="service-payment";   jar="$root\daijia-service\service-payment\target\service-payment-1.0.0.jar"     },
    @{ name="service-dispatch";  jar="$root\daijia-service\service-dispatch\target\service-dispatch-1.0.0.jar"   },
    @{ name="service-system";    jar="$root\daijia-service\service-system\target\service-system-1.0.0.jar"       },
    @{ name="daijia-gateway";    jar="$root\daijia-gateway\target\daijia-gateway-1.0.0.jar"                      }
)

Write-Host "Starting all services..." -ForegroundColor Green
foreach ($svc in $services) {
    Write-Host "  Starting $($svc.name)..." -ForegroundColor Cyan
    Start-Process $java -ArgumentList "-jar", $svc.jar -WindowStyle Minimized
    Start-Sleep -Seconds 2
}

Write-Host ""
Write-Host "All services started! Wait ~30s for them to register with Nacos." -ForegroundColor Green
Write-Host "Ports: auth=8801 passenger=8802 order=8803 driver=8804 map=8805" -ForegroundColor White
Write-Host "       rules=8806 payment=8807 dispatch=8808 system=8809 gateway=8800" -ForegroundColor White
