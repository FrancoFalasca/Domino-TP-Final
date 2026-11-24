@echo off
cd /d "%~dp0"
set JAVAFX=recursos\javafx\javafx-sdk-23.0.2\lib
set CLASES=out\clases;recursos\LibreriaRMIMVC.jar

echo Compilando...
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\compilar.ps1
if errorlevel 1 (
    pause
    exit /b 1
)

start "Servidor Domino" cmd /k java -cp "%CLASES%" ServidorMain 127.0.0.1 8888
echo.
echo Cuando la ventana del servidor diga "Servidor iniciado", apreta una tecla para abrir los jugadores.
pause

start "" javaw --module-path "%JAVAFX%" --add-modules javafx.controls -cp "%CLASES%" ClienteFXMain 127.0.0.1 9999 127.0.0.1 8888
start "" javaw --module-path "%JAVAFX%" --add-modules javafx.controls -cp "%CLASES%" ClienteFXMain 127.0.0.1 9998 127.0.0.1 8888
