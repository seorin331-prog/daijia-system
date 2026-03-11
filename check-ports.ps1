$ports = 8800,8801,8802,8803,8804,8805,8806,8807,8808,8809
$names = "gateway","auth","passenger","order","driver","map","rules","payment","dispatch","system"
for ($i = 0; $i -lt $ports.Count; $i++) {
    $port = $ports[$i]
    $name = $names[$i]
    $result = netstat -ano | Select-String ":$port " | Where-Object { $_ -match "LISTENING" }
    if ($result) {
        $pid_ = ($result[0] -split '\s+')[-1]
        Write-Host "[OK] $port $name PID=$pid_" -ForegroundColor Green
    } else {
        Write-Host "[--] $port $name NOT RUNNING" -ForegroundColor Red
    }
}
