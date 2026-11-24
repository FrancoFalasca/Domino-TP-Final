# Diagrama de clases

```mermaid
classDiagram
    class IObservableRemoto {
        <<interface>>
        +agregarObservador(IObservadorRemoto)
        +removerObservador(IObservadorRemoto)
        +notificarObservadores(Object)
    }
    class ObservableRemoto {
        <<abstract>>
        -ArrayList observadores
    }
    class IObservadorRemoto {
        <<interface>>
        +actualizar(IObservableRemoto, Object)
    }
    class IControladorRemoto {
        <<interface>>
        +setModeloRemoto(IObservableRemoto)
    }
    class Evento {
        <<enumeration>>
        CAMBIO_JUGADORES
        INICIO_PARTIDA
        CAMBIO_TURNO
        FIN_PARTIDA
        PARTIDA_GUARDADA
    }
    class IRemotePartida {
        <<interface>>
        +agregarJugador(nombre) boolean
        +cerrar(IObservadorRemoto, nombre)
        +iniciarPartida() boolean
        +jugarFicha(nombre, indiceFicha, izquierda) boolean
        +robarFicha(nombre) boolean
        +pasarTurno(nombre) boolean
        +guardarPartida(nombre)
        +getMesa() Mesa
        +getJugadores() ArrayList~Jugador~
    }
    class Partida {
        -Pozo pozo
        -ArrayList~Jugador~ jugadores
        -Mesa mesa
        -int turnoActual
        -boolean iniciada
        -boolean terminada
    }
    class Jugador {
        -String nombre
        -ArrayList~Ficha~ fichasJugador
        +fichasJugables(Mesa) ArrayList~Ficha~
    }
    class Mesa {
        -ArrayList~Ficha~ fichasEnMesa
        -Integer extremoIzquierda
        -Integer extremoDerecha
        +colocarIzquierda(Ficha) boolean
        +colocarDerecha(Ficha) boolean
    }
    class Pozo {
        -ArrayList~Ficha~ fichas
        +robarFicha() Ficha
    }
    class Ficha {
        -int izquierdo
        -int derecho
        +mostrarFicha() String
    }
    class Ranking {
        -HashMap victorias
        +sumarVictoria(nombre)
        +getTop5() ArrayList~String~
    }
    class Persistencia {
        +guardarPartida(Partida)$
        +cargarPartida() Partida$
        +guardarRanking(Ranking)$
        +cargarRanking() Ranking$
    }
    class Controlador {
        -IRemotePartida partida
        -IVista vista
        -String nombre
        +setModeloRemoto(IObservableRemoto)
        +unirse(nombre) boolean
        +jugarFicha(indice, izquierda)
        +actualizar(IObservableRemoto, Object)
    }
    class IVista {
        <<interface>>
        +iniciar()
        +mostrarSala()
        +mostrarPartida()
        +mostrarFin()
        +mostrarMensaje(String)
        +mostrarError(String)
    }
    class VistaConsola
    class VistaFX

    IObservableRemoto <|-- IRemotePartida
    IObservableRemoto <|.. ObservableRemoto
    ObservableRemoto <|-- Partida
    IRemotePartida <|.. Partida
    IObservadorRemoto <|-- IControladorRemoto
    IControladorRemoto <|.. Controlador
    ObservableRemoto o-- IObservadorRemoto
    Partida *-- Jugador
    Partida *-- Mesa
    Partida *-- Pozo
    Partida ..> Persistencia
    Persistencia ..> Ranking
    Jugador o-- Ficha
    Mesa o-- Ficha
    Pozo o-- Ficha
    Controlador --> IRemotePartida
    Controlador --> IVista
    IVista <|.. VistaConsola
    IVista <|.. VistaFX
    VistaConsola --> Controlador
    VistaFX --> Controlador
```

## Responsabilidades

| Clase | Responsabilidad |
|---|---|
| Ficha | Guarda los dos números de la ficha. |
| Jugador | Guarda su nombre y sus fichas, y sabe cuáles puede jugar. |
| Mesa | Guarda las fichas jugadas y los extremos, y sabe si una ficha entra de cada lado. |
| Pozo | Crea las 28 fichas mezcladas y deja robar. |
| Partida | Tiene las reglas del juego (jugadores, turnos, jugar, robar, pasar y quién gana). Hereda de ObservableRemoto para avisar los cambios. |
| IRemotePartida | Lo que los clientes le pueden pedir a la partida por RMI. Extiende IObservableRemoto. |
| Evento | Los cambios que avisa la partida (jugadores, inicio, turno, fin y partida guardada). |
| Ranking | Cuenta las victorias de cada jugador y arma el top 5. |
| Persistencia | Guarda y carga la partida y el ranking en archivos. |
| ObservableRemoto, IObservableRemoto, IObservadorRemoto, IControladorRemoto | Son de la librería RMIMVC de la cátedra. Sirven para usar el Observer por RMI. |
| Controlador | Implementa IControladorRemoto. Recibe lo que hace el usuario y se lo pide a la partida. Cuando la partida cambia, le dice a la vista qué mostrar. |
| IVista | Lo que tienen que tener las dos vistas. |
| VistaConsola | Muestra el juego en la consola y lee lo que escribe el usuario. |
| VistaFX | Muestra el juego en una ventana de JavaFX. |
| ServidorMain | Crea o carga la partida y la publica con Servidor (de la librería). |
| ClienteFXMain, ClienteConsolaMain | Crean la vista y el controlador de un jugador y lo conectan con Cliente (de la librería). |
