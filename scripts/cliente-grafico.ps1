$raiz = Split-Path -Parent $PSScriptRoot
$javafx = Join-Path $raiz "recursos\javafx\javafx-sdk-23.0.2\lib"
$clases = (Join-Path $raiz "out\clases") + ";" + (Join-Path $raiz "recursos\LibreriaRMIMVC.jar")
java --module-path $javafx --add-modules javafx.controls -cp $clases ClienteFXMain
