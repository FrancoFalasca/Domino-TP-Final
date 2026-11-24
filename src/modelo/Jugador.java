package modelo;

import java.util.ArrayList;

public class Jugador implements java.io.Serializable {
    private String nombre;
    private ArrayList<Ficha> fichasJugador;

    public Jugador(String nombre) {
        this.nombre = nombre;
        this.fichasJugador = new ArrayList<>();
    }

    public void agregarFicha(Ficha ficha) {
        this.fichasJugador.add(ficha);
    }

    public void quitarFicha(Ficha ficha) {
        fichasJugador.remove(ficha);
    }

    public void vaciarMano() {
        fichasJugador.clear();
    }

    public int cantidadFichasJugador() {
        return this.fichasJugador.size();
    }

    public String getNombre() {
        return nombre;
    }

    public ArrayList<Ficha> getFichasJugador() {
        return fichasJugador;
    }

    public ArrayList<Ficha> fichasJugables(Mesa mesa) {
        ArrayList<Ficha> jugables = new ArrayList<>();
        for (Ficha ficha : this.fichasJugador) {
            if (mesa.puedePonerPorIzquierda(ficha) || mesa.puedePonerPorDerecha(ficha)) {
                jugables.add(ficha);
            }
        }
        return jugables;
    }
}
