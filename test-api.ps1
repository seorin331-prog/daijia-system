$base = "http://localhost:8800"

Write-Host "=== Testing Gateway Routes ===" -ForegroundColor Cyan

# Test 1: auth route
Write-Host "`n[1] POST /auth/passenger/wx-login" -ForegroundColor Yellow
try {
    $r = Invoke-WebRequest -Uri "$base/auth/passenger/wx-login" -Method POST -ContentType "application/json" -Body '{"code":"test_code_123"}' -ErrorAction Stop
    Write-Host "    Status: $($r.StatusCode)" -ForegroundColor Green
    Write-Host "    Body: $($r.Content.Substring(0, [Math]::Min(200, $r.Content.Length)))"
} catch {
    $code = $_.Exception.Response.StatusCode.value__
    Write-Host "    HTTP $code" -ForegroundColor Red
    if ($_.Exception.Response) {
        $stream = $_.Exception.Response.GetResponseStream()
        $body = [System.IO.StreamReader]::new($stream).ReadToEnd()
        Write-Host "    Body: $($body.Substring(0, [Math]::Min(300, $body.Length)))"
    }
}

# Test 2: map route
Write-Host "`n[2] POST /map/route/plan" -ForegroundColor Yellow
try {
    $body = '{"startLng":116.397428,"startLat":39.90923,"endLng":116.407428,"endLat":39.91923}'
    $r = Invoke-WebRequest -Uri "$base/map/route/plan" -Method POST -ContentType "application/json" -Body $body -ErrorAction Stop
    Write-Host "    Status: $($r.StatusCode)" -ForegroundColor Green
    Write-Host "    Body: $($r.Content.Substring(0, [Math]::Min(200, $r.Content.Length)))"
} catch {
    $code = $_.Exception.Response.StatusCode.value__
    Write-Host "    HTTP $code" -ForegroundColor Red
    if ($_.Exception.Response) {
        $stream = $_.Exception.Response.GetResponseStream()
        $body = [System.IO.StreamReader]::new($stream).ReadToEnd()
        Write-Host "    Body: $($body.Substring(0, [Math]::Min(300, $body.Length)))"
    }
}

# Test 3: rules estimate-fee
Write-Host "`n[3] GET /rules/estimate-fee?distance=5&duration=20" -ForegroundColor Yellow
try {
    $r = Invoke-WebRequest -Uri "$base/rules/estimate-fee?distance=5&duration=20" -Method GET -ErrorAction Stop
    Write-Host "    Status: $($r.StatusCode)" -ForegroundColor Green
    Write-Host "    Body: $($r.Content.Substring(0, [Math]::Min(200, $r.Content.Length)))"
} catch {
    $code = $_.Exception.Response.StatusCode.value__
    Write-Host "    HTTP $code" -ForegroundColor Red
    if ($_.Exception.Response) {
        $stream = $_.Exception.Response.GetResponseStream()
        $body = [System.IO.StreamReader]::new($stream).ReadToEnd()
        Write-Host "    Body: $($body.Substring(0, [Math]::Min(300, $body.Length)))"
    }
}
