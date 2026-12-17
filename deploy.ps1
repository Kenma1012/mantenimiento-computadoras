$ErrorActionPreference = "Stop"
$jar = Get-ChildItem "target\*.jar" | Select-Object -First 1
if (-not $jar) { throw "No se encontro el JAR" }

Stop-ScheduledTask -TaskName "AppMantenimiento"
Start-Sleep -Seconds 5
Copy-Item $jar.FullName "C:\despliegue\app.jar" -Force
Start-ScheduledTask -TaskName "AppMantenimiento"

foreach ($i in 1..30) {
  Start-Sleep -Seconds 3
  try {
    Invoke-WebRequest "http://localhost:8090/" -UseBasicParsing | Out-Null
    Write-Host "Despliegue correcto"
    exit 0
  } catch { }
}
throw "La aplicacion no respondio"
