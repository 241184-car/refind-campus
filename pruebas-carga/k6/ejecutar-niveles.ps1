param(
  [string]$K6 = "k6",
  [string]$BaseUrl = "https://refind-campus.chilecentral.cloudapp.azure.com",
  [int[]]$Niveles = @(10, 25, 50, 75, 100),
  [string]$Duracion = "30s"
)

$ErrorActionPreference = "Continue"
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Push-Location $scriptDir
try {
  New-Item -ItemType Directory -Force -Path resultados | Out-Null
  foreach ($vus in $Niveles) {
    $salida = "resultados/carga-${vus}vu.json"
    Write-Host "=== Carga: $vus VUs durante $Duracion ==="
    & $K6 run -e "BASE_URL=$BaseUrl" -e "VUS=$vus" -e "DURACION=$Duracion" -e "SALIDA=$salida" carga.js
    Write-Host "Codigo de salida: $LASTEXITCODE"
  }
} finally {
  Pop-Location
}
