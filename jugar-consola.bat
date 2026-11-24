@echo off
cd /d "%~dp0"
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

start "Jugador 1" cmd /k java -cp "%CLASES%" ClienteConsolaMain 127.0.0.1 9999 127.0.0.1 8888
start "Jugador 2" cmd /k java -cp "%CLASES%" ClienteConsolaMain 127.0.0.1 9998 127.0.0.1 8888
