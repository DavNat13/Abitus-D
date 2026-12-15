# Muestra las migraciones pendientes en Neon y las aplica solo si se confirma.
# Despues ofrece cargar el catalogo de ejercicios (semilla).
# La cadena de conexion se escribe oculta y no se guarda en ningun archivo.
# Usar la cadena directa (sin "-pooler") de la consola de Neon.
$ErrorActionPreference = 'Stop'
$script = Join-Path $PSScriptRoot '..\database\scripts\migrate.mjs'
$previous = $env:DATABASE_URL

try {
    $url = $env:NEON_DATABASE_URL
    if (-not $url) {
        $secure = Read-Host 'Pega la cadena de conexion directa de Neon' -AsSecureString
        $url = [System.Net.NetworkCredential]::new('', $secure).Password
    }
    if (-not $url.StartsWith('postgres')) { throw 'Eso no parece una cadena de conexion de PostgreSQL.' }
    $env:DATABASE_URL = $url.Trim()

    $status = & node $script --status
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo consultar el estado.' }
    $pending = @($status | Where-Object { $_ -like 'pending*' })
    if ($pending.Count -eq 0) {
        Write-Host 'No hay migraciones pendientes.'
    } else {
        $pending | ForEach-Object { Write-Host $_ }
        if ((Read-Host 'Aplicar estas migraciones? (si/no)') -ne 'si') {
            Write-Host 'Sin cambios.'
            return
        }
        & node $script
        if ($LASTEXITCODE -ne 0) { throw 'La migracion fallo; la transaccion se deshizo.' }
    }
    if ((Read-Host 'Cargar tambien el catalogo de ejercicios? (si/no)') -eq 'si') {
        & node (Join-Path $PSScriptRoot '..\database\scripts\seed.mjs')
        if ($LASTEXITCODE -ne 0) { throw 'La carga del catalogo fallo; la transaccion se deshizo.' }
    }
}
finally {
    $env:DATABASE_URL = $previous
}
