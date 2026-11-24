package modelo;

import ar.edu.unlu.rmimvc.observer.IObservadorRemoto;
import ar.edu.unlu.rmimvc.observer.ObservableRemoto;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Collections;

public class Partida extends ObservableRemoto implements IRemotePartida, java.io.Serializable {
    private Pozo pozo;
    private ArrayList<Jugador> jugadores;
    private Mesa mesa;
    private int turnoActual;
    private int pasesSeguidos;
    private boolean iniciada;
    private boolean terminada;
    private String ganador;
    private String ultimoMensaje;

    public Partida() {
        this.pozo = new Pozo();
        this.jugadores = new ArrayList<>();
        this.mesa = new Mesa();
        this.ultimoMensaje = "";
    }

    private void notificar(Evento evento, String mensaje) throws RemoteException {
        ultimoMensaje = mensaje;
        if (iniciada && !terminada) {
            Persistencia.guardarPartida(this);
        }
        notificarObservadores(evento);
    }

    @Override
    public boolean agregarJugador(String nombre) throws RemoteException {
        Jugador existente = buscarJugador(nombre);
        if (iniciada && !terminada) {
            if (existente == null) return false;
            notificar(Evento.CAMBIO_JUGADORES, existente.getNombre() + " volvió a la mesa");
            return true;
        }
        if (existente != null || jugadores.size() == 4) {
            return false;
        }
        jugadores.add(new Jugador(nombre));
        notificar(Evento.CAMBIO_JUGADORES, nombre + " se sentó a la mesa");
        return true;
    }

    @Override
    public void cerrar(IObservadorRemoto controlador, String nombre) throws RemoteException {
        removerObservador(controlador);
        if (nombre == null) return;
        if (iniciada && !terminada) {
            notificar(Evento.CAMBIO_JUGADORES, nombre + " se desconectó");
            return;
        }
        Jugador jugador = buscarJugador(nombre);
        if (jugador != null) {
            jugadores.remove(jugador);
            notificar(Evento.CAMBIO_JUGADORES, nombre + " se fue de la mesa");
        }
    }

    @Override
    public boolean iniciarPartida() throws RemoteException {
        if (jugadores.size() < 2 || (iniciada && !terminada)) {
            return false;
        }
        pozo = new Pozo();
        mesa = new Mesa();
        for (Jugador j : jugadores) {
            j.vaciarMano();
            for (int i = 0; i < 7; i++) {
                j.agregarFicha(pozo.robarFicha());
            }
        }
        turnoActual = indiceQuienEmpieza();
        pasesSeguidos = 0;
        ganador = null;
        iniciada = true;
        terminada = false;
        notificar(Evento.INICIO_PARTIDA, "Se reparten las fichas... Empieza " + jugadores.get(turnoActual).getNombre());
        return true;
    }

    @Override
    public boolean jugarFicha(String nombre, int indiceFicha, boolean izquierda) throws RemoteException {
        Jugador actual = jugadorDeTurno(nombre);
        if (actual == null) return false;

        ArrayList<Ficha> mano = actual.getFichasJugador();
        if (indiceFicha < 0 || indiceFicha >= mano.size()) return false;
        Ficha ficha = mano.get(indiceFicha);

        boolean colocada;
        if (izquierda) {
            colocada = mesa.colocarIzquierda(ficha);
        } else {
            colocada = mesa.colocarDerecha(ficha);
        }
        if (!colocada) return false;

        actual.quitarFicha(ficha);
        pasesSeguidos = 0;

        if (actual.cantidadFichasJugador() == 0) {
            terminarPartida(actual.getNombre(), actual.getNombre() + " jugó " + ficha.mostrarFicha() + ", se quedó sin fichas y ganó!");
        } else {
            String lado = izquierda ? "izquierda" : "derecha";
            pasarAlSiguiente(actual.getNombre() + " jugó " + ficha.mostrarFicha() + " por la " + lado);
        }
        return true;
    }

    @Override
    public boolean robarFicha(String nombre) throws RemoteException {
        Jugador actual = jugadorDeTurno(nombre);
        if (actual == null || !actual.fichasJugables(mesa).isEmpty()) return false;

        Ficha robada = pozo.robarFicha();
        if (robada == null) return false;

        actual.agregarFicha(robada);
        notificar(Evento.CAMBIO_TURNO, actual.getNombre() + " no puede jugar y roba una ficha del pozo");
        return true;
    }

    @Override
    public boolean pasarTurno(String nombre) throws RemoteException {
        Jugador actual = jugadorDeTurno(nombre);
        if (actual == null || !actual.fichasJugables(mesa).isEmpty() || pozo.fichasPozo() > 0) return false;

        pasesSeguidos++;
        if (pasesSeguidos >= jugadores.size()) {
            terminarPartida(null, "Nadie puede jugar, partida bloqueada: Empate!");
        } else {
            pasarAlSiguiente(actual.getNombre() + " no puede jugar y el pozo está vacío: PASA");
        }
        return true;
    }

    @Override
    public void guardarPartida(String nombre) throws RemoteException {
        if (!iniciada || terminada) return;
        notificar(Evento.PARTIDA_GUARDADA, nombre + " guardó la partida");
    }

    private void pasarAlSiguiente(String mensaje) throws RemoteException {
        turnoActual = (turnoActual + 1) % jugadores.size();
        notificar(Evento.CAMBIO_TURNO, mensaje);
    }

    private void terminarPartida(String nombreGanador, String mensaje) throws RemoteException {
        terminada = true;
        ganador = nombreGanador;
        Persistencia.borrarPartida();
        if (nombreGanador != null) {
            Ranking ranking = Persistencia.cargarRanking();
            ranking.sumarVictoria(nombreGanador);
            Persistencia.guardarRanking(ranking);
        }
        notificar(Evento.FIN_PARTIDA, mensaje);
    }

    public int indiceQuienEmpieza() {
        ArrayList<Integer> orden = new ArrayList<>();
        for (int i = 0; i < jugadores.size(); i++) orden.add(i);
        Collections.shuffle(orden);
        return orden.get(0);
    }

    private Jugador jugadorDeTurno(String nombre) {
        if (!iniciada || terminada) return null;
        Jugador actual = jugadores.get(turnoActual);
        if (!actual.getNombre().equalsIgnoreCase(nombre)) return null;
        return actual;
    }

    private Jugador buscarJugador(String nombre) {
        for (Jugador j : jugadores) {
            if (j.getNombre().equalsIgnoreCase(nombre)) return j;
        }
        return null;
    }

    @Override
    public Mesa getMesa() throws RemoteException {
        return mesa;
    }

    @Override
    public ArrayList<Jugador> getJugadores() throws RemoteException {
        return jugadores;
    }

    @Override
    public String getNombreTurno() throws RemoteException {
        if (!iniciada || terminada || turnoActual >= jugadores.size()) return "";
        return jugadores.get(turnoActual).getNombre();
    }

    @Override
    public int getCantidadPozo() throws RemoteException {
        return pozo.fichasPozo();
    }

    @Override
    public boolean isIniciada() throws RemoteException {
        return iniciada;
    }

    @Override
    public boolean isTerminada() throws RemoteException {
        return terminada;
    }

    @Override
    public String getGanador() throws RemoteException {
        return ganador;
    }

    @Override
    public String getUltimoMensaje() throws RemoteException {
        return ultimoMensaje;
    }

    @Override
    public ArrayList<String> getRanking() throws RemoteException {
        return Persistencia.cargarRanking().getTop5();
    }
}
