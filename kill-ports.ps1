8800..8809 | ForEach-Object {
    $port = $_
    $lines = netstat -ano | Select-String ":$port " | Where-Object { $_ -match "LISTENING" }
    foreach ($line in $lines) {
        $pid_ = ($line -split '\s+')[-1]
        if ($pid_ -match '^\d+$') {
            Write-Host "Killing PID $pid_ on port $port"
            Stop-Process -Id $pid_ -Force -ErrorAction SilentlyContinue
        }
    }
}
Write-Host "All done. Free ports:"
8800..8809 | ForEach-Object {
    $port = $_
    $has = netstat -ano | Select-String ":$port " | Where-Object { $_ -match "LISTENING" }
    if ($has) { Write-Host "  $port : OCCUPIED" } else { Write-Host "  $port : free" }
}
