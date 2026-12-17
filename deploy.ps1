$ErrorActionPreference = "Stop"

$jar = Get-ChildItem "target\*.jar" | Select-Object -First 1

if (-not $jar) {
    throw "No se encontro el JAR"
}

Write-Host "Deteniendo backend anterior..."
Stop-ScheduledTask -TaskName "AppMantenimiento"

Start-Sleep -Seconds 5

Write-Host "Copiando nuevo JAR..."
Copy-Item $jar.FullName "C:\despliegue\app.jar" -Force

Write-Host "Iniciando backend..."
Start-ScheduledTask -TaskName "AppMantenimiento"

Write-Host "Verificando disponibilidad del backend..."

foreach ($i in 1..30) {
    Start-Sleep -Seconds 3

    try {
        Invoke-WebRequest "http://localhost:8080/v3/api-docs" -UseBasicParsing -TimeoutSec 5 | Out-Null
        Write-Host "Despliegue correcto"
        exit 0
    } catch {
        Write-Host "Esperando backend. Intento $i de 30"
    }
}

throw "Error: el backend no respondio correctamente"