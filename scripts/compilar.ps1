$raiz = Split-Path -Parent $PSScriptRoot
$javafx = Join-Path $raiz "recursos\javafx\javafx-sdk-23.0.2\lib"
$libreria = Join-Path $raiz "recursos\LibreriaRMIMVC.jar"
$salida = Join-Path $raiz "out\clases"

$fuentes = Get-ChildItem -Path (Join-Path $raiz "src") -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac --module-path $javafx --add-modules javafx.controls -cp $libreria -encoding UTF-8 -d $salida $fuentes
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Write-Host "Compilado"
