$raiz = Split-Path -Parent $PSScriptRoot
$clases = (Join-Path $raiz "out\clases") + ";" + (Join-Path $raiz "recursos\LibreriaRMIMVC.jar")
java -cp $clases ClienteConsolaMain
