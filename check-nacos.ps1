$login = Invoke-RestMethod -Uri 'http://localhost:8848/nacos/v1/auth/login' -Method POST -Body 'username=nacos&password=nacos' -ContentType 'application/x-www-form-urlencoded' -ErrorAction SilentlyContinue
$token = $login.accessToken
Write-Host "Token: $token"

$configs = Invoke-RestMethod -Uri "http://localhost:8848/nacos/v1/cs/configs?tenant=daijia&pageNo=1&pageSize=50&search=accurate&dataId=&group=&accessToken=$token" -ErrorAction SilentlyContinue
Write-Host "Config count: $($configs.totalCount)"
if ($configs.configInfos) {
    $configs.configInfos | ForEach-Object { Write-Host "  - $($_.dataId) [$($_.group)]" }
} else {
    Write-Host "No configs found or auth failed"
}
