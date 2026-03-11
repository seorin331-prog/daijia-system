$javaProcs = Get-Process java -ErrorAction SilentlyContinue
foreach ($proc in $javaProcs) {
    $ports = Get-NetTCPConnection -OwningProcess $proc.Id -ErrorAction SilentlyContinue |
             Where-Object State -eq 'Listen' |
             Select-Object -ExpandProperty LocalPort |
             Sort-Object -Unique
    if ($ports) {
        Write-Host "PID $($proc.Id): [$($ports -join ', ')]"
    }
}
