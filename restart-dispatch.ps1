$java = "C:\Users\25013\.jdks\graalvm-jdk-17.0.12\bin\java.exe"
$jar  = "C:\Users\25013\daijia-system\daijia-service\service-dispatch\target\service-dispatch-1.0.0.jar"

$conn = Get-NetTCPConnection -LocalPort 8808 -ErrorAction SilentlyContinue
if ($conn) {
    Stop-Process -Id $conn.OwningProcess -Force -ErrorAction SilentlyContinue
    Write-Host "Stopped old service-dispatch" -ForegroundColor Yellow
    Start-Sleep -Seconds 2
}

Write-Host "Starting service-dispatch..." -ForegroundColor Green
Start-Process $java -ArgumentList "-jar", $jar
Write-Host "Started. Wait ~15s then test." -ForegroundColor Cyan
