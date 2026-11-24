# Dominó - TP Final POO

Juego de dominó en red para 2 a 4 jugadores. Se puede jugar con interfaz gráfica (JavaFX) o por consola. Para la red se usa la librería RMIMVC de la cátedra (está en `recursos/LibreriaRMIMVC.jar`).

## Requisitos

- Java 23
- JavaFX SDK 23.0.2 para Windows: se baja de https://gluonhq.com/products/javafx/ y se descomprime en `recursos/javafx`, tiene que quedar la carpeta `recursos/javafx/javafx-sdk-23.0.2`.

## Cómo ejecutarlo

Con doble clic:
- `jugar-fx.bat`: abre el servidor y dos jugadores con ventana.
- `jugar-consola.bat`: abre el servidor y dos jugadores por consola.

Por separado (desde PowerShell, en la carpeta del proyecto):
- `.\scripts\compilar.ps1`
- `.\scripts\servidor.ps1`
- `.\scripts\cliente-grafico.ps1` o `.\scripts\cliente-consola.ps1`

El servidor usa por defecto el puerto 8888. Cada jugador tiene que usar un puerto distinto (9999, 9998, etc).

## Paquetes

- modelo: Partida, Jugador, Mesa, Pozo, Ficha, Ranking, Persistencia, IRemotePartida, Evento
- controlador: Controlador
- vista: IVista, VistaConsola, VistaFX

## Reglas

- Se reparten 7 fichas a cada jugador y empieza uno al azar.
- Si no tenés ficha para jugar, robás del pozo hasta conseguir una. Si el pozo está vacío, pasás.
- Gana el que se queda sin fichas. Si nadie puede jugar, es empate.

## Persistencia

- La partida se guarda en `partida.ser` después de cada jugada. Con "Guardar y salir" se puede seguir otro día: al abrir el servidor pregunta si se quiere cargar.
- El ranking se guarda en `ranking.ser` y muestra los 5 jugadores con más victorias.
