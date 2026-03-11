$base = "http://localhost:8800"

Write-Host "=== Step 1: Login ===" -ForegroundColor Cyan
$loginBody = '{"code":"test_wx_code_12345"}'
try {
    $loginResp = Invoke-RestMethod -Uri "$base/auth/passenger/wx-login" -Method POST -ContentType "application/json" -Body $loginBody -ErrorAction Stop
    $token = $loginResp.data.token
    Write-Host "Login OK! Token: $($token.Substring(0,[Math]::Min(30,$token.Length)))..." -ForegroundColor Green
} catch {
    Write-Host "Login FAILED: $($_.Exception.Message)" -ForegroundColor Red
    exit
}

$headers = @{ "Authorization" = "Bearer $token" }

Write-Host "`n=== Step 2: Plan Route ===" -ForegroundColor Cyan
$routeBody = '{"fromLng":116.397428,"fromLat":39.90923,"toLng":116.407428,"toLat":39.91923}'
try {
    $routeResp = Invoke-RestMethod -Uri "$base/map/route/plan" -Method POST -ContentType "application/json" -Body $routeBody -Headers $headers -ErrorAction Stop
    $dist = $routeResp.data.distance
    $dur = $routeResp.data.duration
    Write-Host "Route OK! Distance=$dist km, Duration=$dur min" -ForegroundColor Green
} catch {
    Write-Host "Route FAILED: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== Step 3: Estimate Fee ===" -ForegroundColor Cyan
try {
    $feeResp = Invoke-RestMethod -Uri "$base/rules/estimate-fee?distance=5&duration=20" -Method GET -Headers $headers -ErrorAction Stop
    Write-Host "Fee OK! Total=$($feeResp.data.totalAmount)" -ForegroundColor Green
} catch {
    Write-Host "Fee FAILED: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== Step 4: Create Order ===" -ForegroundColor Cyan
$orderBody = '{"startLocation":"北京市朝阳区","startLng":116.397428,"startLat":39.90923,"endLocation":"北京市海淀区","endLng":116.407428,"endLat":39.91923,"estimateDistance":5.00,"estimateMinute":20,"estimateAmount":45.00}'
try {
    $orderResp = Invoke-RestMethod -Uri "$base/order/create" -Method POST -ContentType "application/json" -Body $orderBody -Headers $headers -ErrorAction Stop
    Write-Host "Order OK! OrderId=$($orderResp.data.id)" -ForegroundColor Green
} catch {
    Write-Host "Order FAILED: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $stream = $_.Exception.Response.GetResponseStream()
        $body = [System.IO.StreamReader]::new($stream).ReadToEnd()
        Write-Host "  Response: $body" -ForegroundColor Yellow
    }
}
