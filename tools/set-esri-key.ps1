# Guarda la clave de Esri en gradle.properties del usuario, fuera del repositorio.
# La clave se escribe oculta. Los demas renglones del archivo no se tocan.
param([string]$Path = (Join-Path $env:USERPROFILE '.gradle\gradle.properties'))
$ErrorActionPreference = 'Stop'

$key = $env:ESRI_API_KEY
if (-not $key) {
    $secure = Read-Host 'Pega la API key de ArcGIS (solo mapas base)' -AsSecureString
    $key = [System.Net.NetworkCredential]::new('', $secure).Password
}
$key = $key.Trim()
if ($key -notmatch '^[A-Za-z0-9._-]+$') { throw 'La clave tiene caracteres inesperados.' }

# Latin-1 es la codificacion de los archivos .properties y conserva cada byte.
$latin1 = [System.Text.Encoding]::GetEncoding(28591)
$lines = @()
if (Test-Path $Path) { $lines = [System.IO.File]::ReadAllLines($Path, $latin1) }
$lines = @($lines | Where-Object { $_ -notmatch '^\s*abitusd\.esriKey\s*=' })
$lines += "abitusd.esriKey=$key"
[System.IO.File]::WriteAllLines($Path, [string[]]$lines, $latin1)
Write-Host 'Clave guardada. El mapa satelital aparece en el proximo APK que se compile.'
