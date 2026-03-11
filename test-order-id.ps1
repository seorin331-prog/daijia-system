$base = "http://localhost:8800"
$loginResp = Invoke-RestMethod -Uri "$base/auth/passenger/wx-login" -Method POST -ContentType "application/json" -Body '{"code":"test_code_order_check"}' -ErrorAction Stop
$token = $loginResp.data.token
$headers = @{ "Authorization" = "Bearer $token" }

$orderBody = '{"startLocation":"北京市朝阳区","startLng":116.397428,"startLat":39.90923,"endLocation":"北京市海淀区","endLng":116.407428,"endLat":39.91923,"estimateDistance":5.00,"estimateMinute":20,"estimateAmount":45.00}'
$orderResp = Invoke-RestMethod -Uri "$base/order/create" -Method POST -ContentType "application/json" -Body $orderBody -Headers $headers -ErrorAction Stop

Write-Host "Full response:" -ForegroundColor Cyan
$orderResp | ConvertTo-Json -Depth 5
