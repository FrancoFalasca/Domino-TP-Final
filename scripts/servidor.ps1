$raiz = Split-Path -Parent $PSScriptRoot
Set-Location $raiz
java -cp "out\clases;recursos\LibreriaRMIMVC.jar" ServidorMain
