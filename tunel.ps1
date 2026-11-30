# Levanta el túnel de Cloudflare hacia el front (puerto 3000) y guarda la URL
# en %USERPROFILE%\los_andes.properties (TUNEL_URL), que es de donde la lee el back.
# Uso: powershell -ExecutionPolicy Bypass -File tunel.ps1   (dejar la ventana abierta)

$log = Join-Path $env:TEMP "cloudflared_los_andes.log"
Remove-Item $log -ErrorAction SilentlyContinue

$proc = Start-Process cloudflared -ArgumentList "tunnel --url http://localhost:3000" `
        -RedirectStandardError $log -PassThru -WindowStyle Hidden

$url = $null
for ($i = 0; $i -lt 60 -and -not $url; $i++) {
    Start-Sleep -Seconds 1
    if (Test-Path $log) {
        $m = Select-String -Path $log -Pattern 'https://[a-z0-9-]+\.trycloudflare\.com' | Select-Object -First 1
        if ($m) { $url = $m.Matches[0].Value }
    }
}

if (-not $url) {
    Write-Host "No se pudo obtener la URL del tunel. Revisa $log"
    Stop-Process -Id $proc.Id -ErrorAction SilentlyContinue
    exit 1
}

$props = Join-Path $env:USERPROFILE "los_andes.properties"
$lineas = @()
if (Test-Path $props) {
    $lineas = @(Get-Content $props | Where-Object { $_ -notmatch '^\s*(TUNEL_URL|FRONTEND_URL)\s*=' })
}
$lineas += "TUNEL_URL=$url"
Set-Content -Path $props -Value $lineas -Encoding ASCII

Write-Host "Tunel activo: $url"
Write-Host "URL guardada en $props. Cerra esta ventana (o Ctrl+C) para cortar el tunel."
try { Wait-Process -Id $proc.Id } finally { Stop-Process -Id $proc.Id -ErrorAction SilentlyContinue }
